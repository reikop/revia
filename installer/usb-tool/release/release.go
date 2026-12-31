// REVIA © 2026 reikop. See LICENSE.
// Package release finds the latest GitHub release and downloads its files, each checked against the release's
// SHA256SUMS.txt.
package release

import (
	"github.com/reikop/revia/installer/usb-tool/internal/display"

	"bufio"
	"context"
	"crypto/sha256"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"io"
	"net/http"
	"os"
	"path/filepath"
	"strings"
	"time"
)

// Repo is where releases come from; API is GitHub's REST API (tests point it at a local server).
var (
	Repo = "reikop/revia"
	API  = "https://api.github.com"
)

// Sums is the checksum list every release carries.
const Sums = "SHA256SUMS.txt"

// Release is one published release.
type Release struct {
	Tag     string            `json:"tag"`
	Version string            `json:"version"` // the tag without its v
	Assets  map[string]string `json:"-"`       // file name -> download URL
}

var client = &http.Client{Timeout: 10 * time.Minute}

func get(ctx context.Context, url string) (*http.Response, error) {
	return getWith(ctx, url, client)
}

func getWith(ctx context.Context, url string, httpClient *http.Client) (*http.Response, error) {
	req, err := http.NewRequestWithContext(ctx, http.MethodGet, url, nil)
	if err != nil {
		return nil, err
	}
	req.Header.Set("User-Agent", "revia-usb-tool")
	resp, err := httpClient.Do(req)
	if err != nil {
		return nil, err
	}
	if resp.StatusCode != http.StatusOK {
		resp.Body.Close()
		return nil, fmt.Errorf("%s: HTTP %d", url, resp.StatusCode)
	}
	return resp, nil
}

type listing struct {
	Tag        string `json:"tag_name"`
	Draft      bool   `json:"draft"`
	Prerelease bool   `json:"prerelease"`
	Assets     []struct {
		Name string `json:"name"`
		URL  string `json:"browser_download_url"`
	} `json:"assets"`
}

func (entry listing) release() *Release {
	r := &Release{Tag: entry.Tag, Version: strings.TrimPrefix(entry.Tag, "v"), Assets: map[string]string{}}
	for _, a := range entry.Assets {
		r.Assets[a.Name] = a.URL
	}
	return r
}

// Latest is the newest non-pre-release release.
func Latest(ctx context.Context) (*Release, error) {
	resp, err := get(ctx, API+"/repos/"+Repo+"/releases/latest")
	if err != nil {
		return nil, fmt.Errorf(display.Text("최신 릴리스 확인 실패 (인터넷 연결을 확인하세요): %w", "Cannot check latest release. Check connection: %w"), err)
	}
	defer resp.Body.Close()
	var body listing
	if err := json.NewDecoder(io.LimitReader(resp.Body, 4<<20)).Decode(&body); err != nil {
		return nil, fmt.Errorf(display.Text("릴리스 정보 해석: %w", "Parse release: %w"), err)
	}
	return body.release(), nil
}

// WithImage finds an initial-install asset even after a later app-only release.
// A bad checksum or failed download never triggers a fallback.
func (r *Release) WithImage(ctx context.Context, name string) (*Release, error) {
	if r.Has(name) {
		return r, nil
	}
	for page := 1; ; page++ {
		resp, err := get(ctx, fmt.Sprintf("%s/repos/%s/releases?per_page=20&page=%d", API, Repo, page))
		if err != nil {
			return nil, err
		}
		var entries []listing
		err = json.NewDecoder(io.LimitReader(resp.Body, 8<<20)).Decode(&entries)
		resp.Body.Close()
		if err != nil {
			return nil, err
		}
		for _, entry := range entries {
			if entry.Draft || entry.Prerelease || entry.Tag == "" {
				continue
			}
			if found := entry.release(); found.Has(name) {
				return found, nil
			}
		}
		if !strings.Contains(resp.Header.Get("Link"), `rel="next"`) {
			break
		}
	}
	return nil, fmt.Errorf(display.Text("아직 정식 릴리스에 이 모델의 설치 이미지가 없습니다 (%s).", "No published installation image for this model yet (%s)."), name)
}

// Has reports whether the release carries a file.
func (r *Release) Has(name string) bool { return r.Assets[name] != "" }

// sums reads the release's SHA256SUMS.txt.
func (r *Release) sums(ctx context.Context) (map[string]string, error) {
	if !r.Has(Sums) {
		return nil, fmt.Errorf(display.Text("릴리스 %s에 %s가 없습니다", "Release %s lacks %s"), r.Tag, Sums)
	}
	resp, err := get(ctx, r.Assets[Sums])
	if err != nil {
		return nil, err
	}
	defer resp.Body.Close()
	out := map[string]string{}
	s := bufio.NewScanner(io.LimitReader(resp.Body, 1<<20))
	for s.Scan() {
		f := strings.Fields(s.Text())
		if len(f) == 2 && len(f[0]) == 64 {
			out[strings.TrimPrefix(f[1], "*")] = strings.ToLower(f[0])
		}
	}
	return out, s.Err()
}

// Fetch downloads one release file into dir and checks it against SHA256SUMS.txt; progress gets bytes so far.
func (r *Release) Fetch(ctx context.Context, name, dir string, progress func(done, total int64)) (string, error) {
	return r.FetchChecked(ctx, name, dir, 0, "", progress)
}

// FetchChecked also verifies a known digest before transferring a large image.
func (r *Release) FetchChecked(ctx context.Context, name, dir string, size int64, digest string, progress func(done, total int64)) (string, error) {
	if !r.Has(name) {
		return "", fmt.Errorf(display.Text("릴리스 %s에 %s가 없습니다", "Release %s lacks %s"), r.Tag, name)
	}
	sums, err := r.sums(ctx)
	if err != nil {
		return "", err
	}
	want := sums[name]
	if want == "" {
		return "", fmt.Errorf(display.Text("%s에 %s가 없습니다", "%s lacks %s"), Sums, name)
	}
	if digest != "" && digest != want {
		return "", fmt.Errorf("%s", display.Text("릴리스와 도구의 이미지 SHA-256이 다릅니다. 최신 도구를 확인하세요.", "Image SHA-256 differs from the tool catalog. Check for a newer tool."))
	}
	transfer := client
	if size > 0 {
		transfer = &http.Client{Timeout: time.Hour, Transport: client.Transport}
	}
	resp, err := getWith(ctx, r.Assets[name], transfer)
	if err != nil {
		return "", fmt.Errorf(display.Text("%s 받기 실패: %w", "Download %s failed: %w"), name, err)
	}
	defer resp.Body.Close()
	if err := os.MkdirAll(dir, 0o755); err != nil {
		return "", err
	}
	dst := filepath.Join(dir, name)
	f, err := os.Create(dst + ".part")
	if err != nil {
		return "", err
	}
	h := sha256.New()
	pr := &progressReader{r: resp.Body, total: resp.ContentLength, fn: progress}
	if size > 0 {
		pr.r = io.LimitReader(resp.Body, size+1)
		pr.total = size
	}
	n, err := io.Copy(io.MultiWriter(f, h), pr)
	if err == nil && size > 0 && n != size {
		err = fmt.Errorf(display.Text("이미지 크기가 다릅니다 (%d / %d)", "Image size mismatch (%d / %d)"), n, size)
	}
	if cerr := f.Close(); err == nil {
		err = cerr
	}
	if err != nil {
		os.Remove(dst + ".part")
		return "", fmt.Errorf(display.Text("%s 받기 실패: %w", "Download %s failed: %w"), name, err)
	}
	if got := hex.EncodeToString(h.Sum(nil)); got != want {
		os.Remove(dst + ".part")
		return "", fmt.Errorf(display.Text("%s의 SHA-256이 %s와 다릅니다", "SHA-256 of %s differs from %s"), name, Sums)
	}
	return dst, os.Rename(dst+".part", dst)
}

type progressReader struct {
	r     io.Reader
	done  int64
	total int64
	fn    func(done, total int64)
}

func (p *progressReader) Read(b []byte) (int, error) {
	n, err := p.r.Read(b)
	p.done += int64(n)
	if p.fn != nil {
		p.fn(p.done, p.total)
	}
	return n, err
}
