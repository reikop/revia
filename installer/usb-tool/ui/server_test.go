package ui

import (
	"github.com/reikop/revia/installer/usb-tool/internal/display"

	"context"
	"crypto/sha256"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"net/http"
	"net/http/httptest"
	"os"
	"path/filepath"
	"strings"
	"testing"
	"time"

	"github.com/reikop/revia/installer/usb-tool/drives"
	"github.com/reikop/revia/installer/usb-tool/firmware"
	"github.com/reikop/revia/installer/usb-tool/internal/testbundle"
	"github.com/reikop/revia/installer/usb-tool/job"
	"github.com/reikop/revia/installer/usb-tool/release"
)

func init() { job.Key = &testbundle.Key().PublicKey }

type fixture struct {
	t       *testing.T
	s       *Server
	h       http.Handler
	host    string
	mount   string
	formats []string
}

func newFixture(t *testing.T) *fixture {
	zip, _ := os.ReadFile(testbundle.WriteZip(t.TempDir(), testbundle.Files("1.16.0", 36, 22)))
	var gh *httptest.Server
	gh = httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		switch r.URL.Path {
		case "/latest":
			fmt.Fprintf(w, `{"tag_name":"v1.16.0","assets":[{"name":"revia-usb-update.zip","browser_download_url":"%s/z"},{"name":"SHA256SUMS.txt","browser_download_url":"%s/s"}]}`, gh.URL, gh.URL)
		case "/z":
			w.Write(zip)
		case "/s":
			d := sha256.Sum256(zip)
			fmt.Fprintf(w, "%s  revia-usb-update.zip\n", hex.EncodeToString(d[:]))
		}
	}))
	t.Cleanup(gh.Close)
	f := &fixture{t: t, mount: t.TempDir(), host: "127.0.0.1:5555"}
	f.s = New(Options{
		Version: "1.16.0",
		Cache:   t.TempDir(),
		List: func() ([]drives.Drive, error) {
			return []drives.Drive{{ID: "disk9", Mount: f.mount, FS: "FAT32", Scheme: "MBR", Partitions: 1, Size: 8 << 30, Free: 4 << 30}}, nil
		},
		Latest: func(ctx context.Context) (*release.Release, error) {
			release.API = gh.URL
			req, _ := http.NewRequestWithContext(ctx, "GET", gh.URL+"/latest", nil)
			resp, err := http.DefaultClient.Do(req)
			if err != nil {
				return nil, err
			}
			defer resp.Body.Close()
			var b struct {
				Tag    string `json:"tag_name"`
				Assets []struct {
					Name string `json:"name"`
					URL  string `json:"browser_download_url"`
				} `json:"assets"`
			}
			json.NewDecoder(resp.Body).Decode(&b)
			r := &release.Release{Tag: b.Tag, Version: strings.TrimPrefix(b.Tag, "v"), Assets: map[string]string{}}
			for _, a := range b.Assets {
				r.Assets[a.Name] = a.URL
			}
			return r, nil
		},
		Format: func(id string, size int64, p drives.Progress) error {
			p(0.6, display.Text("FAT32로 포맷하는 중", "Formatting FAT32"))
			f.formats = append(f.formats, id)
			return nil
		},
		Eject:  func(drives.Drive) error { return nil },
		Verify: func(drives.Drive) (string, error) { return "ok", nil },
	})
	f.h = f.s.Handler(f.host)
	return f
}

func (f *fixture) do(method, path, body string, mod func(*http.Request)) *httptest.ResponseRecorder {
	r := httptest.NewRequest(method, "http://"+f.host+path, strings.NewReader(body))
	r.Host = f.host
	if method == "POST" {
		r.Header.Set("Content-Type", "application/json")
	}
	if mod != nil {
		mod(r)
	}
	w := httptest.NewRecorder()
	f.h.ServeHTTP(w, r)
	return w
}

func (f *fixture) api(name string) string { return "/" + f.s.token + "/api/" + name }

func (f *fixture) wait() *Job {
	for i := 0; i < 200; i++ {
		f.s.mu.Lock()
		j := f.s.job
		done := j != nil && !j.Running
		f.s.mu.Unlock()
		if done {
			return j
		}
		time.Sleep(20 * time.Millisecond)
	}
	f.t.Fatal("job did not finish")
	return nil
}

func TestGuards(t *testing.T) {
	f := newFixture(t)
	if w := f.do("GET", "/"+f.s.token+"/", "", nil); w.Code != 200 || !strings.Contains(w.Body.String(), "REVIA USB") {
		t.Fatal("page", w.Code)
	}
	if w := f.do("GET", "/wrongtoken/", "", nil); w.Code != 404 {
		t.Fatal("no token", w.Code)
	}
	if w := f.do("GET", f.api("state"), "", func(r *http.Request) { r.Host = "evil.example:5555" }); w.Code != 403 {
		t.Fatal("host", w.Code)
	}
	if w := f.do("POST", f.api("format"), `{"id":"disk9"}`, func(r *http.Request) { r.Header.Set("Content-Type", "text/plain") }); w.Code != 415 {
		t.Fatal("content type", w.Code)
	}
	if w := f.do("POST", f.api("format"), `{"id":"disk9","size":8589934592}`, nil); w.Code != 409 || len(f.formats) != 0 {
		t.Fatal("format without confirmation", w.Code)
	}
	if w := f.do("POST", f.api("format"), strings.Replace(`{"id":"disk9","size":1,"confirm":"포맷"}`, "포맷", display.Text("포맷", "FORMAT"), 1), nil); w.Code != 200 {
		t.Fatal(w.Code)
	}
	if j := f.wait(); j.Error == "" || len(f.formats) != 0 {
		t.Fatal("format with a different size ran", j.Error)
	}
	if w := f.do("POST", f.api("format"), fmt.Sprintf(strings.Replace(`{"id":"disk9","size":%d,"confirm":"포맷"}`, "포맷", display.Text("포맷", "FORMAT"), 1), int64(8<<30)), nil); w.Code != 200 {
		t.Fatal(w.Code)
	}
	if j := f.wait(); j.Error != "" || len(f.formats) != 1 || j.Progress != 1 || !strings.Contains(strings.Join(j.Log, "\n"), display.Text("FAT32로 포맷하는 중", "Formatting FAT32")) {
		t.Fatal("format", j.Error, f.formats, j.Progress, j.Log)
	}
	// A 1 TB USB disk is listed but never formatted.
	f.s.opt.List = func() ([]drives.Drive, error) { return []drives.Drive{{ID: "disk9", Size: 1 << 40, FS: "APFS"}}, nil }
	f.do("POST", f.api("format"), fmt.Sprintf(strings.Replace(`{"id":"disk9","size":%d,"confirm":"포맷"}`, "포맷", display.Text("포맷", "FORMAT"), 1), int64(1<<40)), nil)
	if j := f.wait(); !strings.Contains(j.Error, display.Text("너무 큽니다", "Format limit")) || len(f.formats) != 1 {
		t.Fatal("big disk formatted", j.Error)
	}
}

func TestWriteFlowAndState(t *testing.T) {
	f := newFixture(t)
	f.s.refreshLatest()
	if w := f.do("POST", f.api("write"), `{"id":"disk9"}`, nil); w.Code != 200 {
		t.Fatal(w.Code, w.Body.String())
	}
	if j := f.wait(); j.Error != "" {
		t.Fatal(j.Error, j.Log)
	}
	w := f.do("GET", f.api("state"), "", nil)
	var st struct {
		Latest struct{ Version string }
		Drives []struct {
			ID    string
			Stick job.OnStick
		}
	}
	json.Unmarshal(w.Body.Bytes(), &st)
	if st.Latest.Version != "1.16.0" || len(st.Drives) != 1 || st.Drives[0].Stick.State != "ok" || st.Drives[0].Stick.Release != "1.16.0" {
		t.Fatal(w.Body.String())
	}
	if w := f.do("POST", f.api("check"), `{"id":"disk9","deep":true}`, nil); w.Code != 200 {
		t.Fatal(w.Code)
	}
	j := f.wait()
	if j.Error != "" || len(j.Findings) == 0 {
		t.Fatal(j.Error)
	}
	for _, x := range j.Findings {
		if x.Status != drives.OK {
			t.Errorf("%+v", x)
		}
	}
	if w := f.do("POST", f.api("write"), `{"id":"nope"}`, nil); w.Code != 200 {
		t.Fatal(w.Code)
	}
	if j := f.wait(); !strings.Contains(j.Error, display.Text("찾지 못했습니다", "removed or changed")) {
		t.Fatal(j.Error)
	}
}

func TestFirmwareAction(t *testing.T) {
	old := firmware.Supported
	defer func() { firmware.Supported = old }()
	data := []byte("fake-sorento-um-image")
	sum := sha256.Sum256(data)
	firmware.Supported = []firmware.Variant{{
		Kind: "standard", Label: "test", Asset: "revia-sorento-um-standard-upgrade.lgk",
		Bytes: int64(len(data)), SHA256: hex.EncodeToString(sum[:]), Models: "UMAS.S5ALN.KR",
	}}
	asset := data
	var gh *httptest.Server
	gh = httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		switch r.URL.Path {
		case "/latest":
			fmt.Fprintf(w, `{"tag_name":"v1.16.0","assets":[{"name":"revia-sorento-um-standard-upgrade.lgk","browser_download_url":"%s/a"},{"name":"SHA256SUMS.txt","browser_download_url":"%s/s"}]}`, gh.URL, gh.URL)
		case "/a":
			w.Write(asset)
		case "/s":
			d := sha256.Sum256(asset)
			fmt.Fprintf(w, "%s  revia-sorento-um-standard-upgrade.lgk\n", hex.EncodeToString(d[:]))
		}
	}))
	defer gh.Close()
	mount := t.TempDir()
	oldLatest := release.API
	release.API = gh.URL
	defer func() { release.API = oldLatest }()
	fs := New(Options{
		Version: "test", Cache: t.TempDir(),
		List: func() ([]drives.Drive, error) {
			return []drives.Drive{{ID: "disk9", Mount: mount, FS: "FAT32", Scheme: "MBR", Partitions: 1, Size: 8 << 30, Free: 4 << 30}}, nil
		},
		Latest: func(ctx context.Context) (*release.Release, error) {
			req, _ := http.NewRequestWithContext(ctx, "GET", gh.URL+"/latest", nil)
			resp, err := http.DefaultClient.Do(req)
			if err != nil {
				return nil, err
			}
			defer resp.Body.Close()
			var b struct {
				Tag    string `json:"tag_name"`
				Assets []struct {
					Name string `json:"name"`
					URL  string `json:"browser_download_url"`
				} `json:"assets"`
			}
			json.NewDecoder(resp.Body).Decode(&b)
			r := &release.Release{Tag: b.Tag, Version: strings.TrimPrefix(b.Tag, "v"), Assets: map[string]string{}}
			for _, a := range b.Assets {
				r.Assets[a.Name] = a.URL
			}
			return r, nil
		},
		Eject: func(drives.Drive) error { return nil },
	})
	h := fs.Handler("127.0.0.1:5555")
	do := func(path, body string) *httptest.ResponseRecorder {
		r := httptest.NewRequest("POST", "http://127.0.0.1:5555"+path, strings.NewReader(body))
		r.Host = "127.0.0.1:5555"
		r.Header.Set("Content-Type", "application/json")
		w := httptest.NewRecorder()
		h.ServeHTTP(w, r)
		return w
	}
	path := "/" + fs.token + "/api/firmware"
	card := fmt.Sprintf(`{"id":"disk9","size":8589934592,"mount":%q,"model":"UMAS.S5ALN.KR","confirm":"`, mount)
	if w := do(path, card+`WRONG"}`); w.Code != 200 {
		t.Fatal(w.Code)
	}
	for i := 0; i < 200; i++ {
		fs.mu.Lock()
		j := fs.job
		done := j != nil && !j.Running
		fs.mu.Unlock()
		if done {
			if j.Error == "" {
				t.Fatal("wrong confirm accepted")
			}
			break
		}
		time.Sleep(10 * time.Millisecond)
	}
	if w := do(path, card+display.Text("쓰기", "WRITE")+`"}`); w.Code != 200 {
		t.Fatal(w.Code)
	}
	for i := 0; i < 400; i++ {
		fs.mu.Lock()
		j := fs.job
		done := j != nil && !j.Running
		fs.mu.Unlock()
		if done {
			if j.Error != "" {
				t.Fatal(j.Error, j.Log)
			}
			break
		}
		time.Sleep(10 * time.Millisecond)
	}
	if b, _ := os.ReadFile(filepath.Join(mount, "upgrade.lgk")); string(b) != string(data) {
		t.Fatalf("not written: %q", b)
	}
}
