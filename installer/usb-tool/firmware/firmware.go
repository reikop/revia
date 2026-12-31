// REVIA © 2026 reikop. See LICENSE.
// Package firmware writes a verified Korean LG head-unit minimal firmware image to an SD card.
package firmware

import (
	"context"
	"crypto/sha256"
	"encoding/hex"
	"fmt"
	"io"
	"os"
	"path/filepath"
	"sort"
	"strings"

	"github.com/reikop/revia/installer/usb-tool/drives"
	"github.com/reikop/revia/installer/usb-tool/internal/display"
	"github.com/reikop/revia/installer/usb-tool/release"
)

// Variant describes one supported Korean LG update image in a REVIA release.
type Variant struct {
	Kind   string `json:"kind"`
	Label  string `json:"label"`
	Asset  string `json:"asset"`
	Bytes  int64  `json:"bytes"`
	SHA256 string `json:"sha256"`
	Models string `json:"models"`
}

// Option is one selectable navigation model. Multiple models may share an asset.
type Option struct {
	Model string `json:"model"`
	Label string `json:"label"`
	Asset string `json:"asset"`
	Bytes int64  `json:"bytes"`
}

// Supported contains the 16 Korean LG koecn package groups built for REVIA.
// The two shared packages cover 29 models including the four Sorento UM models;
// the other 14 packages cover the remaining 32 models.
var Supported = []Variant{
	{
		Kind:   "345945",
		Label:  display.Text("국내 LG 공용 표준형 8모델 (쏘렌토 UM 포함)", "Korean LG shared standard 8 models (includes Sorento UM)"),
		Asset:  "revia-lg-345945-upgrade.lgk",
		Bytes:  1220430577,
		SHA256: "996b33a6b4790d12bb075dc397d8177b7805a6a8f0b895dc4dc608d3f6cf1ebb",
		Models: "BDAS.S5ALN.KR, DECH.S5ALN.KR, JABS.S5ALN.KR, QLCS.S5ALN.KR, TAMAS.S5ALN.KR, TAMBS.S5ALN.KR, UMAS.S5ALN.KR, YBBS.S5ALN.KR",
	},
	{
		Kind:   "345588",
		Label:  display.Text("국내 LG 공용 UVO 21모델 (쏘렌토 UM 포함)", "Korean LG shared UVO 21 models (includes Sorento UM)"),
		Asset:  "revia-lg-345588-upgrade.lgk",
		Bytes:  1811654349,
		SHA256: "b99bbf9193ca632f6b184fc5022c94fc9b5029a3ce0c80d82165b9e90cfd7d33",
		Models: "BDAS.S5ALC.KR, BDBS.S5ALC.KR, DEAE.S5ALC.KR, DEAP.S5ALC.KR, DEBE.S5ALC.KR, DECH.S5ALC.KR, HMAS.S5ALC.KR, HMBS.S5ALC.KR, JACS.S5ALC.KR, JFCH.S5ALC.KR, JFDS.S5ALC.KR, QLCS.S5ALC.KR, QLDS.S5ALC.KR, QLES.S5ALC.KR, QLFS.S5ALC.KR, UMAS.S5ALC.KR, UMBS.S5ALC.KR, UMCS.S5ALC.KR, YBCS.S5ALC.KR, YPCS.S5ALC.KR, YPDS.S5ALC.KR",
	},
	{
		Kind:   "345946",
		Label:  display.Text("기아 스팅어 UVO 3모델", "Kia Stinger UVO 3 models"),
		Asset:  "revia-lg-345946-upgrade.lgk",
		Bytes:  1741294433,
		SHA256: "023e7b209e38093deff9272fa72985ab3465c29f100ccc6bf9d14dc9ee045116",
		Models: "CKAS.S5ALC.KR, CKBS.S5ALC.KR, CKCS.S5ALC.KR",
	},
	{
		Kind:   "345947",
		Label:  display.Text("기아 스팅어 표준형 일반 1모델", "Kia Stinger standard non-UVO"),
		Asset:  "revia-lg-345947-upgrade.lgk",
		Bytes:  1206704697,
		SHA256: "7a0d28628bc09dc01df6ee057175031860db54bbb6145d939e9ab3333cf3feb5",
		Models: "CKAS.S5ALN.KR",
	},
	{
		Kind:   "345948",
		Label:  display.Text("기아 K7 2019 UVO 1모델", "Kia K7 2019 UVO"),
		Asset:  "revia-lg-345948-upgrade.lgk",
		Bytes:  1741294433,
		SHA256: "77a061a3337c8bac4019d1ab42508f79a64393b3c927ef74aa7fc5952d59615f",
		Models: "YGDS.S5ALC.KR",
	},
	{
		Kind:   "345949",
		Label:  display.Text("기아 K7 2018·2019 표준형 일반 1모델", "Kia K7 2018/2019 standard non-UVO"),
		Asset:  "revia-lg-345949-upgrade.lgk",
		Bytes:  1206704697,
		SHA256: "69a279bf245d42a7cb3f48015ddae37313e6c3ab164317d4a8e319ddaf73922e",
		Models: "YGCS.S5ALN.KR",
	},
	{
		Kind:   "345950",
		Label:  display.Text("기아 K7 하이브리드 UVO 1모델", "Kia K7 Hybrid UVO"),
		Asset:  "revia-lg-345950-upgrade.lgk",
		Bytes:  1722419397,
		SHA256: "7596eb53ca732cdd1ce3419de454684fccffaeccd5c16bcca7dcc55f95828c33",
		Models: "YGAH.S5ALC.KR",
	},
	{
		Kind:   "345951",
		Label:  display.Text("기아 K7 하이브리드 표준형 일반 1모델", "Kia K7 Hybrid standard non-UVO"),
		Asset:  "revia-lg-345951-upgrade.lgk",
		Bytes:  1198315669,
		SHA256: "47e6b2b39a9b35a91b888df10f13963f5d28137f22fe0fb3baa663b0528d1fdf",
		Models: "YGAH.S5ALN.KR",
	},
	{
		Kind:   "345952",
		Label:  display.Text("기아 K7 하이브리드 2018 UVO 1모델", "Kia K7 Hybrid 2018 UVO"),
		Asset:  "revia-lg-345952-upgrade.lgk",
		Bytes:  1741294433,
		SHA256: "a62decb9b4f959d5deeef65c1373b455b1bcaab5771e73ada066403f37b90bc8",
		Models: "YGBH.S5ALC.KR",
	},
	{
		Kind:   "345953",
		Label:  display.Text("기아 K7 하이브리드 2018 표준형 일반 1모델", "Kia K7 Hybrid 2018 standard non-UVO"),
		Asset:  "revia-lg-345953-upgrade.lgk",
		Bytes:  1206704697,
		SHA256: "8eb8809cbe545c210f0b284054e3222f32be4a3639d78c595b7374ae95fb8773",
		Models: "YGBH.S5ALN.KR",
	},
	{
		Kind:   "345954",
		Label:  display.Text("현대 아반떼 AD·아이오닉 하이브리드 경제형 2모델", "Hyundai Avante AD / IONIQ Hybrid economy 2 models"),
		Asset:  "revia-lg-345954-upgrade.lgk",
		Bytes:  938446423,
		SHA256: "8a81c4104a84c512c4946464abca428c7e9ffe0f45b7ae9ef5eb20d3c4b9de85",
		Models: "ADAS.S5ALN.KR, AEAH.S5ALN.KR",
	},
	{
		Kind:   "346347",
		Label:  display.Text("기아 K5 2015·스포티지 QL 2015 경제형 2모델", "Kia K5 2015 / Sportage QL 2015 economy 2 models"),
		Asset:  "revia-lg-346347-upgrade.lgk",
		Bytes:  936783447,
		SHA256: "0cb5d062a3044568dfe07bd45ffd598d2181d9319f85d47992e29f4f2b047819",
		Models: "JFAS.S5ALN.KR, QLAS.S5ALN.KR",
	},
	{
		Kind:   "346348",
		Label:  display.Text("현대 그랜드 스타렉스 2016·2018 경제형 2모델", "Hyundai Grand Starex 2016/2018 economy 2 models"),
		Asset:  "revia-lg-346348-upgrade.lgk",
		Bytes:  942641179,
		SHA256: "8d6710cc39b823d0defbfb60d4656649c28b77ae1304b50d34abe94810c47e02",
		Models: "TQAS.S5ALN.KR, TQBS.S5ALN.KR",
	},
	{
		Kind:   "346349",
		Label:  display.Text("기아 경제형 공용 14모델", "Kia shared economy 14 models"),
		Asset:  "revia-lg-346349-upgrade.lgk",
		Bytes:  968241803,
		SHA256: "af4ea27711ef42f0ef0c399f3be143d9678680c6643091059b5041cab4671538",
		Models: "DEAH.S5ALN.KR, DEBH.S5ALN.KR, JAAS.S5ALN.KR, JFAH.S5ALN.KR, JFBH.S5ALN.KR, JFBS.S5ALN.KR, JFCS.S5ALN.KR, PSAS.S5ALN.KR, QLBS.S5ALN.KR, RPAS.S5ALN.KR, YBAS.S5ALN.KR, YDAS.S5ALN.KR, YPAS.S5ALN.KR, YPBS.S5ALN.KR",
	},
	{
		Kind:   "346350",
		Label:  display.Text("기아 올 뉴 K7 경제형 1모델", "Kia All New K7 economy"),
		Asset:  "revia-lg-346350-upgrade.lgk",
		Bytes:  936333763,
		SHA256: "01f298af46f59c78049043a7bcb47a3b736ef36ffb03bef6a1861d2a156a5d87",
		Models: "YGAS.S5ALN.KR",
	},
	{
		Kind:   "346351",
		Label:  display.Text("기아 K7 2017 경제형 1모델", "Kia K7 2017 economy"),
		Asset:  "revia-lg-346351-upgrade.lgk",
		Bytes:  936333763,
		SHA256: "6eefc28118a879d3b7c29df188074a723672a10e83fc1ad61ab76fcf3f04ce6f",
		Models: "YGBS.S5ALN.KR",
	},
}

// Options lists only full model IDs for which we have an exact image mapping.
func Options() []Option {
	out := make([]Option, 0, len(modelNames))
	for model, label := range modelNames {
		if v, err := Get(model); err == nil {
			out = append(out, Option{Model: model, Label: label, Asset: v.Asset, Bytes: v.Bytes})
		}
	}
	sort.Slice(out, func(i, j int) bool {
		if out[i].Label == out[j].Label {
			return out[i].Model < out[j].Model
		}
		return out[i].Label < out[j].Label
	})
	return out
}

// Select is the GUI boundary. Only the CLI accepts package IDs and legacy aliases.
func Select(model string) (Variant, error) {
	if _, ok := modelNames[model]; !ok {
		return Variant{}, fmt.Errorf("%s", display.Text("전체 내비 모델명을 선택하세요.", "Select the full head unit model."))
	}
	return Get(model)
}

// Get returns a variant by package kind, legacy Sorento alias, or exact model code.
func Get(kind string) (Variant, error) {
	key := strings.TrimSpace(kind)
	for _, v := range Supported {
		if v.Kind == key {
			return v, nil
		}
	}
	if key == "standard" {
		key = "345945"
	} else if key == "uvo" {
		key = "345588"
	}
	for _, v := range Supported {
		if v.Kind == key {
			return v, nil
		}
		for _, model := range strings.Split(v.Models, ",") {
			if strings.EqualFold(strings.TrimSpace(model), key) {
				return v, nil
			}
		}
	}
	return Variant{}, fmt.Errorf("%s%s", display.Text("지원하는 LG 모델명 또는 이미지 ID를 찾지 못했습니다: ", "Unknown Korean LG model or image ID: "), kind)
}

// Check verifies the exact image size and SHA-256 before anything is written.
func Check(path string, v Variant) error {
	fi, err := os.Stat(path)
	if err != nil {
		return fmt.Errorf(display.Text("이미지 파일을 읽지 못했습니다: %w", "Cannot read image file: %w"), err)
	}
	if !fi.Mode().IsRegular() {
		return fmt.Errorf("%s", display.Text("이미지가 일반 파일이 아닙니다", "Image is not a regular file"))
	}
	if fi.Size() != v.Bytes {
		return fmt.Errorf(display.Text("%s 크기가 맞지 않습니다 (%d, 예상 %d)", "%s size mismatch (%d, expected %d)"), v.Asset, fi.Size(), v.Bytes)
	}
	f, err := os.Open(path)
	if err != nil {
		return err
	}
	defer f.Close()
	h := sha256.New()
	if _, err := io.Copy(h, f); err != nil {
		return err
	}
	got := hex.EncodeToString(h.Sum(nil))
	if got != v.SHA256 {
		return fmt.Errorf(display.Text("%s의 SHA-256이 맞지 않습니다 (%s)", "%s SHA-256 mismatch (%s)"), v.Asset, got)
	}
	return nil
}

func checkCard(d drives.Drive, v Variant) error {
	if d.Mount == "" || d.FS != "FAT32" {
		return fmt.Errorf("%s", display.Text("FAT32로 마운트된 별도 SD카드를 선택하세요.", "Select a separate mounted FAT32 SD card."))
	}
	if d.Free > 0 && d.Free < v.Bytes+(16<<20) {
		return fmt.Errorf(display.Text("SD카드 공간 부족 (%s 남음, %s 필요)", "Not enough space on the SD card (%s free, %s needed)"), drives.Bytes(d.Free), drives.Bytes(v.Bytes+(16<<20)))
	}
	return checkRoot(d.Mount)
}

// Recognize factory map media before downloading and again before writing.
func checkRoot(mount string) error {
	entries, err := os.ReadDir(mount)
	if err != nil {
		return err
	}
	var data, bin, voice, version, navi bool
	for _, e := range entries {
		name := strings.ToLower(e.Name())
		data = data || name == "data"
		bin = bin || name == "bin"
		voice = voice || name == "vr2_6"
		version = version || strings.HasSuffix(name, ".ver")
		navi = navi || strings.HasPrefix(name, "hkmc_navi") && strings.HasSuffix(name, ".apk")
		if name == "upgrade.lgk" && (e.IsDir() || e.Type()&os.ModeSymlink != 0) {
			return fmt.Errorf("%s", display.Text("기존 upgrade.lgk가 일반 파일이 아닙니다.", "Existing upgrade.lgk is not a regular file."))
		}
	}
	if navi || data && (bin || voice || version) {
		return fmt.Errorf("%s", display.Text("지도 파일이 있는 카드입니다. 원본을 보관하고 다른 SD카드를 선택하세요.", "Map files detected. Keep the original and select another SD card."))
	}
	return nil
}

// CardJob keeps the GUI and CLI on the same selection, integrity and drive checks.
type CardJob struct {
	Latest   func(context.Context) (*release.Release, error)
	Find     func(string) (drives.Drive, error)
	Cache    string
	Log      func(string)
	Progress func(float64, string)
}

// A pre-downloaded asset lives beside the Windows executable or the macOS app bundle.
// The model catalog supplies the exact basename. Never search the target card or cwd.
func localImage(executable string, v Variant) (string, error) {
	dir := filepath.Dir(executable)
	bundle := filepath.Dir(filepath.Dir(dir))
	if filepath.Base(dir) == "MacOS" && filepath.Base(filepath.Dir(dir)) == "Contents" && strings.HasSuffix(bundle, ".app") {
		dir = filepath.Dir(bundle)
	}
	path := filepath.Join(dir, v.Asset)
	file, err := os.Lstat(path)
	if os.IsNotExist(err) {
		return "", nil
	}
	if err != nil {
		return "", err
	}
	if !file.Mode().IsRegular() {
		return "", fmt.Errorf(display.Text("도구 옆의 %s 파일을 확인하세요.", "Check the local file next to the tool: %s"), v.Asset)
	}
	return path, nil
}

func (j CardJob) Run(ctx context.Context, d drives.Drive, v Variant, image string) error {
	if err := checkCard(d, v); err != nil {
		return err
	}
	if j.Log == nil {
		j.Log = func(string) {}
	}
	if j.Progress == nil {
		j.Progress = func(float64, string) {}
	}
	if image == "" {
		if exe, err := os.Executable(); err == nil {
			image, err = localImage(exe, v)
			if err != nil {
				return err
			}
		}
	}
	if image != "" {
		j.Log(display.Text("로컬 이미지 확인 · ", "Checking local image · ") + filepath.Base(image))
	}
	if image == "" {
		latest, err := j.Latest(ctx)
		if err != nil {
			return err
		}
		rel, err := latest.WithImage(ctx, v.Asset)
		if err != nil {
			return err
		}
		if j.Cache != "" {
			if err = os.MkdirAll(j.Cache, 0o755); err != nil {
				return err
			}
		}
		dir, err := os.MkdirTemp(j.Cache, "revia-sd-")
		if err != nil {
			return err
		}
		defer os.RemoveAll(dir)
		j.Log(display.Text("설치 이미지 다운로드 · ", "Installation image · ") + rel.Tag + " · " + v.Asset)
		image, err = rel.FetchChecked(ctx, v.Asset, dir, v.Bytes, v.SHA256, func(done, total int64) {
			if total > 0 {
				j.Progress(float64(done)/float64(total), display.Text("받는 중", "Downloading"))
			}
		})
		if err != nil {
			return err
		}
	}
	j.Progress(0, display.Text("이미지 확인 중", "Verifying image"))
	if err := Check(image, v); err != nil {
		return err
	}
	current, err := j.Find(d.ID)
	if err != nil {
		return err
	}
	if current.ID != d.ID || current.Size != d.Size || current.Mount != d.Mount || current.Volume != d.Volume || current.VolSize != d.VolSize || current.Model != d.Model || current.Name != d.Name {
		return fmt.Errorf("%s", display.Text("다운로드 중 저장 장치가 바뀌었습니다. 다시 선택하세요.", "Storage device changed during download. Select it again."))
	}
	if err := checkCard(current, v); err != nil {
		return err
	}
	j.Progress(0, display.Text("SD카드에 쓰는 중", "Writing to SD card"))
	return writeVerified(image, current.Mount, v, j.Log, func(f float64) {
		if f >= 1 {
			j.Progress(0, display.Text("SD카드 다시 읽어 확인 중", "Verifying SD card contents"))
			return
		}
		j.Progress(f, display.Text("SD카드에 쓰는 중", "Writing to SD card"))
	})
}

// Write copies image to <mount>/upgrade.lgk, verifies the read-back copy, and leaves other files alone.
// The caller must confirm the target is FAT32 and the selected model matches v.
func Write(image, mount string, v Variant, log func(string), progress func(float64)) error {
	if err := Check(image, v); err != nil {
		return err
	}
	if err := checkRoot(mount); err != nil {
		return err
	}
	return writeVerified(image, mount, v, log, progress)
}

func writeVerified(image, mount string, v Variant, log func(string), progress func(float64)) error {
	if log == nil {
		log = func(string) {}
	}
	log(fmt.Sprintf(display.Text("%s 이미지 크기·SHA-256 확인", "%s image size and SHA-256 verified"), v.Label))
	final := filepath.Join(mount, "upgrade.lgk")
	remove := func(name string) { _ = os.Remove(name) }
	src, err := os.Open(image)
	if err != nil {
		return err
	}
	defer src.Close()
	f, err := os.CreateTemp(mount, ".revia-*.part")
	if err != nil {
		return fmt.Errorf(display.Text("SD카드에 쓸 수 없습니다: %w", "Cannot write to SD card: %w"), err)
	}
	part := f.Name()
	old := part + ".old"
	buf := make([]byte, 4<<20)
	var done int64
	for {
		n, rerr := src.Read(buf)
		if n > 0 {
			if _, err := f.Write(buf[:n]); err != nil {
				f.Close()
				remove(part)
				return fmt.Errorf(display.Text("SD카드 쓰기 실패: %w", "Writing SD card failed: %w"), err)
			}
			done += int64(n)
			if progress != nil && v.Bytes > 0 {
				progress(float64(done) / float64(v.Bytes))
			}
		}
		if rerr == io.EOF {
			break
		}
		if rerr != nil {
			f.Close()
			remove(part)
			return rerr
		}
	}
	if err := f.Sync(); err != nil {
		f.Close()
		remove(part)
		return err
	}
	if err := f.Close(); err != nil {
		remove(part)
		return err
	}
	if err := Check(part, v); err != nil {
		remove(part)
		return err
	}
	if _, err := os.Stat(final); err == nil {
		if err := os.Rename(final, old); err != nil {
			remove(part)
			return err
		}
	}
	if err := os.Rename(part, final); err != nil {
		remove(part)
		if _, e := os.Stat(old); e == nil {
			_ = os.Rename(old, final)
		}
		return err
	}
	remove(old)
	log(display.Text("SD카드에서 다시 읽어 SHA-256 확인", "Read-back from SD card SHA-256 verified"))
	log(display.Text("SD카드 루트에 upgrade.lgk 준비 완료. 원래 지도 SD카드는 따로 보관하세요.", "upgrade.lgk is ready at the SD root. Keep the original map SD card separately."))
	return nil
}

// AssetNames returns release asset names in display order.
func AssetNames() []string {
	out := make([]string, 0, len(Supported))
	for _, v := range Supported {
		out = append(out, v.Asset)
	}
	return out
}

// IsFirmwareAsset reports whether name is one of the supported release images.
func IsFirmwareAsset(name string) bool {
	for _, v := range Supported {
		if v.Asset == name && strings.HasSuffix(name, ".lgk") {
			return true
		}
	}
	return false
}
