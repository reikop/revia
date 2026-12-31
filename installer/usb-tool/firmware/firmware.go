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
		SHA256: "bb5aea7605efbcf15a87b364019afe29ca00c862b743447c4859ecab9d191301",
		Models: "BDAS.S5ALN.KR, DECH.S5ALN.KR, JABS.S5ALN.KR, QLCS.S5ALN.KR, TAMAS.S5ALN.KR, TAMBS.S5ALN.KR, UMAS.S5ALN.KR, YBBS.S5ALN.KR",
	},
	{
		Kind:   "345588",
		Label:  display.Text("국내 LG 공용 UVO 21모델 (쏘렌토 UM 포함)", "Korean LG shared UVO 21 models (includes Sorento UM)"),
		Asset:  "revia-lg-345588-upgrade.lgk",
		Bytes:  1811654349,
		SHA256: "adecc41bfa30c8f76f15dfcfd1583cd6701fde7f53de6250e95ad56c25936e87",
		Models: "BDAS.S5ALC.KR, BDBS.S5ALC.KR, DEAE.S5ALC.KR, DEAP.S5ALC.KR, DEBE.S5ALC.KR, DECH.S5ALC.KR, HMAS.S5ALC.KR, HMBS.S5ALC.KR, JACS.S5ALC.KR, JFCH.S5ALC.KR, JFDS.S5ALC.KR, QLCS.S5ALC.KR, QLDS.S5ALC.KR, QLES.S5ALC.KR, QLFS.S5ALC.KR, UMAS.S5ALC.KR, UMBS.S5ALC.KR, UMCS.S5ALC.KR, YBCS.S5ALC.KR, YPCS.S5ALC.KR, YPDS.S5ALC.KR",
	},
	{
		Kind:   "345946",
		Label:  display.Text("기아 스팅어 UVO 3모델", "Kia Stinger UVO 3 models"),
		Asset:  "revia-lg-345946-upgrade.lgk",
		Bytes:  1741294433,
		SHA256: "9ca53293df3bc2cd4ab6631578ea1f5fadfa02491acacdd86c49e7f9144faba3",
		Models: "CKAS.S5ALC.KR, CKBS.S5ALC.KR, CKCS.S5ALC.KR",
	},
	{
		Kind:   "345947",
		Label:  display.Text("기아 스팅어 표준형 일반 1모델", "Kia Stinger standard non-UVO"),
		Asset:  "revia-lg-345947-upgrade.lgk",
		Bytes:  1206704697,
		SHA256: "571593a813a066854fe35a990c00b28bd1cb841c2eaffc93cbdc9674c65e237c",
		Models: "CKAS.S5ALN.KR",
	},
	{
		Kind:   "345948",
		Label:  display.Text("기아 K7 2019 UVO 1모델", "Kia K7 2019 UVO"),
		Asset:  "revia-lg-345948-upgrade.lgk",
		Bytes:  1741294433,
		SHA256: "9e51b6f645744c6f12e04cfd54e32273bb775c2a5aa0842dcf2b3e39fc71a0ec",
		Models: "YGDS.S5ALC.KR",
	},
	{
		Kind:   "345949",
		Label:  display.Text("기아 K7 2018·2019 표준형 일반 1모델", "Kia K7 2018/2019 standard non-UVO"),
		Asset:  "revia-lg-345949-upgrade.lgk",
		Bytes:  1206704697,
		SHA256: "445af9b30535732885b105c9417be8f2d69b2d17abd3083c25dbe2c982d56014",
		Models: "YGCS.S5ALN.KR",
	},
	{
		Kind:   "345950",
		Label:  display.Text("기아 K7 하이브리드 UVO 1모델", "Kia K7 Hybrid UVO"),
		Asset:  "revia-lg-345950-upgrade.lgk",
		Bytes:  1722419397,
		SHA256: "5facef445e2e8fdb4fd9c06b1e022aae9cec9b4eeb0a6cbcce0b9c411f30a805",
		Models: "YGAH.S5ALC.KR",
	},
	{
		Kind:   "345951",
		Label:  display.Text("기아 K7 하이브리드 표준형 일반 1모델", "Kia K7 Hybrid standard non-UVO"),
		Asset:  "revia-lg-345951-upgrade.lgk",
		Bytes:  1198315669,
		SHA256: "5817500f15275435b669237fb4ac6fd140bced21582a5f174fc9dfbf90bdb118",
		Models: "YGAH.S5ALN.KR",
	},
	{
		Kind:   "345952",
		Label:  display.Text("기아 K7 하이브리드 2018 UVO 1모델", "Kia K7 Hybrid 2018 UVO"),
		Asset:  "revia-lg-345952-upgrade.lgk",
		Bytes:  1741294433,
		SHA256: "436ff3e1e0d9332f70b086a0f08b2f943561184d8b3e935af6c4998e204f380c",
		Models: "YGBH.S5ALC.KR",
	},
	{
		Kind:   "345953",
		Label:  display.Text("기아 K7 하이브리드 2018 표준형 일반 1모델", "Kia K7 Hybrid 2018 standard non-UVO"),
		Asset:  "revia-lg-345953-upgrade.lgk",
		Bytes:  1206704697,
		SHA256: "f9635c6a614512d3ee27ede4d6cd713c9a83b4d7d5c38586c185af5899d851b2",
		Models: "YGBH.S5ALN.KR",
	},
	{
		Kind:   "345954",
		Label:  display.Text("현대 아반떼 AD·아이오닉 하이브리드 경제형 2모델", "Hyundai Avante AD / IONIQ Hybrid economy 2 models"),
		Asset:  "revia-lg-345954-upgrade.lgk",
		Bytes:  938446423,
		SHA256: "857b474d1ec0d9ba85040de895791d5fd086a3cd2f8d49100e9727ce1e958c41",
		Models: "ADAS.S5ALN.KR, AEAH.S5ALN.KR",
	},
	{
		Kind:   "346347",
		Label:  display.Text("기아 K5 2015·스포티지 QL 2015 경제형 2모델", "Kia K5 2015 / Sportage QL 2015 economy 2 models"),
		Asset:  "revia-lg-346347-upgrade.lgk",
		Bytes:  936783447,
		SHA256: "9085000ade5a249fbab2e10e575523794c7ae0f2798b051c6356912c073c2da2",
		Models: "JFAS.S5ALN.KR, QLAS.S5ALN.KR",
	},
	{
		Kind:   "346348",
		Label:  display.Text("현대 그랜드 스타렉스 2016·2018 경제형 2모델", "Hyundai Grand Starex 2016/2018 economy 2 models"),
		Asset:  "revia-lg-346348-upgrade.lgk",
		Bytes:  942641179,
		SHA256: "2d7784da00626921fa7ea6fbe5800faf906b5c48dc1d03c944c7882926b8a039",
		Models: "TQAS.S5ALN.KR, TQBS.S5ALN.KR",
	},
	{
		Kind:   "346349",
		Label:  display.Text("기아 경제형 공용 14모델", "Kia shared economy 14 models"),
		Asset:  "revia-lg-346349-upgrade.lgk",
		Bytes:  968241803,
		SHA256: "1320093a4c58bab001d070138fc6b501401929e642f711a14608941268c1680c",
		Models: "DEAH.S5ALN.KR, DEBH.S5ALN.KR, JAAS.S5ALN.KR, JFAH.S5ALN.KR, JFBH.S5ALN.KR, JFBS.S5ALN.KR, JFCS.S5ALN.KR, PSAS.S5ALN.KR, QLBS.S5ALN.KR, RPAS.S5ALN.KR, YBAS.S5ALN.KR, YDAS.S5ALN.KR, YPAS.S5ALN.KR, YPBS.S5ALN.KR",
	},
	{
		Kind:   "346350",
		Label:  display.Text("기아 올 뉴 K7 경제형 1모델", "Kia All New K7 economy"),
		Asset:  "revia-lg-346350-upgrade.lgk",
		Bytes:  936333763,
		SHA256: "f2b1d94129cdf4834b30038a1d231df44667b32e089cb73362e7800edf58aee7",
		Models: "YGAS.S5ALN.KR",
	},
	{
		Kind:   "346351",
		Label:  display.Text("기아 K7 2017 경제형 1모델", "Kia K7 2017 economy"),
		Asset:  "revia-lg-346351-upgrade.lgk",
		Bytes:  936333763,
		SHA256: "2a34cf03fad6ff87eb252e38dffa4adf26fcafd2f28440e817542b56fc89f264",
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
