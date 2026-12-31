// REVIA © 2026 reikop. See LICENSE.
package firmware

import (
	"context"
	"crypto/sha256"
	"encoding/hex"
	"os"
	"path/filepath"
	"strings"
	"testing"

	"github.com/reikop/revia/installer/usb-tool/drives"
)

func testVariant(t *testing.T, data []byte) (Variant, string) {
	t.Helper()
	p := filepath.Join(t.TempDir(), "image.lgk")
	if err := os.WriteFile(p, data, 0o644); err != nil {
		t.Fatal(err)
	}
	d := sha256.Sum256(data)
	return Variant{Kind: "standard", Label: "test", Asset: "test.lgk", Bytes: int64(len(data)), SHA256: hex.EncodeToString(d[:])}, p
}

func TestWriteVerifiesAndKeepsOtherFiles(t *testing.T) {
	v, img := testVariant(t, []byte("firmware-image-data"))
	mount := t.TempDir()
	os.WriteFile(filepath.Join(mount, "keep.txt"), []byte("keep"), 0o644)
	os.WriteFile(filepath.Join(mount, "upgrade.lgk"), []byte("old"), 0o644)
	var logs []string
	var last float64
	if err := Write(img, mount, v, func(s string) { logs = append(logs, s) }, func(f float64) { last = f }); err != nil {
		t.Fatal(err)
	}
	if last != 1 {
		t.Fatalf("progress=%v", last)
	}
	if b, _ := os.ReadFile(filepath.Join(mount, "upgrade.lgk")); string(b) != "firmware-image-data" {
		t.Fatal("image not written")
	}
	if b, _ := os.ReadFile(filepath.Join(mount, "keep.txt")); string(b) != "keep" {
		t.Fatal("other file changed")
	}
	if _, err := os.Stat(filepath.Join(mount, "upgrade.lgk.part")); err == nil {
		t.Fatal("part left")
	}
	if _, err := os.Stat(filepath.Join(mount, "upgrade.lgk.old")); err == nil {
		t.Fatal("old left")
	}
	if !strings.Contains(strings.Join(logs, "\n"), "Read-back") && !strings.Contains(strings.Join(logs, "\n"), "다시 읽어") {
		t.Fatal(logs)
	}
}

func TestRejectsWrongImageWithoutTouchingMount(t *testing.T) {
	v, img := testVariant(t, []byte("firmware-image-data"))
	mount := t.TempDir()
	os.WriteFile(filepath.Join(mount, "upgrade.lgk"), []byte("old"), 0o644)
	v.SHA256 = strings.Repeat("0", 64)
	if err := Write(img, mount, v, nil, nil); err == nil {
		t.Fatal("accepted wrong hash")
	}
	if b, _ := os.ReadFile(filepath.Join(mount, "upgrade.lgk")); string(b) != "old" {
		t.Fatal("mount changed")
	}
}

func TestSupportedCoversAllKoreanLGGroups(t *testing.T) {
	if len(Supported) != 16 {
		t.Fatalf("variants=%d, want 16", len(Supported))
	}
	models := map[string]string{}
	assets := map[string]bool{}
	for _, v := range Supported {
		if assets[v.Asset] {
			t.Fatalf("duplicate asset: %s", v.Asset)
		}
		assets[v.Asset] = true
		for _, model := range strings.Split(v.Models, ",") {
			model = strings.TrimSpace(model)
			if model == "" {
				t.Fatalf("empty model in %s", v.Kind)
			}
			if old, ok := models[model]; ok {
				t.Fatalf("model %s in both %s and %s", model, old, v.Kind)
			}
			models[model] = v.Kind
			got, err := Get(model)
			if err != nil || got.Kind != v.Kind {
				t.Fatalf("Get(%s)=%v,%v", model, got.Kind, err)
			}
		}
	}
	if len(models) != 61 {
		t.Fatalf("models=%d, want 61", len(models))
	}
	if len(Options()) != len(models) || len(modelNames) != len(models) {
		t.Fatalf("selector has %d options, %d labels and %d models", len(Options()), len(modelNames), len(models))
	}
	for _, option := range Options() {
		v, err := Select(option.Model)
		if err != nil || option.Label == "" || v.Kind != models[option.Model] || v.Bytes != option.Bytes || v.Asset != option.Asset {
			t.Fatalf("bad model choice %+v", option)
		}
	}
	for _, bad := range []string{"", "uvo", "345588", "UMAS", "UMAS.S5ALC", "OTHER.KR"} {
		if _, err := Select(bad); err == nil {
			t.Fatalf("GUI selected non-model %q", bad)
		}
	}
	for alias, want := range map[string]string{"standard": "345945", "uvo": "345588", "UMAS.S5ALN.KR": "345945", "CKAS.S5ALC.KR": "345946"} {
		got, err := Get(alias)
		if err != nil || got.Kind != want {
			t.Fatalf("Get(%s)=%s,%v; want %s", alias, got.Kind, err, want)
		}
	}
	if _, err := Get("UNKNOWN.S5ALN.KR"); err == nil {
		t.Fatal("unknown model accepted")
	}
}

func TestMapCardAndReplacedReader(t *testing.T) {
	v, img := testVariant(t, []byte("test firmware"))
	d := drives.Drive{ID: "card", Mount: t.TempDir(), Size: 8 << 30, Free: 4 << 30, FS: "FAT32", Name: "SD"}
	path := filepath.Join(d.Mount, "upgrade.lgk")
	if err := os.WriteFile(path, []byte("factory"), 0644); err != nil {
		t.Fatal(err)
	}
	reader := d
	job := CardJob{Find: func(id string) (drives.Drive, error) { return reader, nil }}
	for _, dir := range []string{"data", "BIN"} {
		if err := os.Mkdir(filepath.Join(d.Mount, dir), 0755); err != nil {
			t.Fatal(err)
		}
	}
	if err := job.Run(context.Background(), d, v, img); err == nil {
		t.Fatal("map card accepted")
	}
	if err := os.Remove(filepath.Join(d.Mount, "BIN")); err != nil {
		t.Fatal(err)
	}
	reader.Name = "OTHER"
	if err := job.Run(context.Background(), d, v, img); err == nil {
		t.Fatal("replaced reader accepted")
	}
	reader = d
	reader.Free = 1
	if err := job.Run(context.Background(), d, v, img); err == nil {
		t.Fatal("full card accepted")
	}
	if data, err := os.ReadFile(path); err != nil || string(data) != "factory" {
		t.Fatal("original changed")
	}
	for _, suffix := range []string{".old", ".part"} {
		if err := os.WriteFile(path+suffix, []byte("keep"), 0644); err != nil {
			t.Fatal(err)
		}
	}
	reader = d
	if err := job.Run(context.Background(), d, v, img); err != nil {
		t.Fatal(err)
	}
	for _, suffix := range []string{".old", ".part"} {
		if data, err := os.ReadFile(path + suffix); err != nil || string(data) != "keep" {
			t.Fatal("unrelated file removed")
		}
	}
}

func TestImageBesideToolOnly(t *testing.T) {
	v, img := testVariant(t, []byte("local test data"))
	v.Asset = filepath.Base(img)
	dir := filepath.Dir(img)
	for _, exe := range []string{filepath.Join(dir, "REVIA-USB.exe"), filepath.Join(dir, "REVIA USB.app", "Contents", "MacOS", "revia-usb-tool")} {
		if got, err := localImage(exe, v); err != nil || got != img {
			t.Fatalf("%q: got %q, %v", exe, got, err)
		}
		other := v
		other.Asset = "different.lgk"
		if got, err := localImage(exe, other); err != nil || got != "" {
			t.Fatalf("used a different model: %s", got)
		}
	}
}
