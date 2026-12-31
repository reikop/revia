// REVIA © 2026 reikop. See LICENSE.
// Command revia-usb-tool prepares a USB stick for the REVIA's USB update (My Apps → USB 업데이트)
// and, for Korean LG koecn models, the minimal firmware update SD card.
//
// Run without arguments it opens its own window (macOS WKWebView, Windows WebView2): it lists USB sticks, reads the update files on them and
// compares their version with the latest GitHub release, checks the stick for the head unit (FAT32, MBR, room,
// write/read), formats it FAT32 and writes the latest bundle after checking its signature and hashes. At start it
// updates itself from the latest release (--no-update skips that).
//
//	revia-usb-tool [--no-update] [--browser | --no-browser]
//	revia-usb-tool list | check ID | write ID [--zip FILE] | format ID --size BYTES --yes | eject ID | version
//	revia-usb-tool firmware ID --kind MODEL_OR_ID --yes [--image FILE]
//	revia-usb-tool firmware list
package main

import (
	"github.com/reikop/revia/installer/usb-tool/internal/display"

	"context"
	"errors"
	"flag"
	"fmt"
	"os"
	"os/exec"
	"path/filepath"
	"runtime"
	"time"

	"github.com/reikop/revia/installer/usb-tool/drives"
	"github.com/reikop/revia/installer/usb-tool/firmware"
	"github.com/reikop/revia/installer/usb-tool/job"
	"github.com/reikop/revia/installer/usb-tool/release"
	"github.com/reikop/revia/installer/usb-tool/selfupdate"
	"github.com/reikop/revia/installer/usb-tool/ui"
)

// version is set at release build time (-ldflags "-X main.version=1.16.0"); "dev" never self-updates.
var version = "dev"

func main() {
	attachConsole()
	if err := run(os.Args[1:]); err != nil {
		fmt.Fprintln(os.Stderr, display.Text("오류:", "Error:"), err)
		os.Exit(1)
	}
}

func run(args []string) error {
	fs := flag.NewFlagSet("revia-usb-tool", flag.ContinueOnError)
	noUpdate := fs.Bool("no-update", false, display.Text("시작할 때 자기 업데이트를 하지 않음", "Skip tool updates on startup"))
	browser := fs.Bool("browser", false, display.Text("자체 창 대신 기본 브라우저에서 열기", "Open in default browser"))
	noBrowser := fs.Bool("no-browser", false, display.Text("창도 브라우저도 열지 않고 주소만 출력", "Print URL without opening a window"))
	zipFile := fs.String("zip", "", display.Text("write: 받아 둔 revia-usb-update.zip을 사용", "write: use a local revia-usb-update.zip"))
	yes := fs.Bool("yes", false, display.Text("format/firmware: 확인 없이 진행", "format/firmware: skip confirmation"))
	size := fs.Int64("size", 0, display.Text("format: list가 보여 준 그 디스크의 바이트 크기 (디스크 번호는 다시 꽂으면 다른 USB에 붙을 수 있음)", "format: exact byte size from list (disk numbers may be reused)"))
	kind := fs.String("kind", "", display.Text("firmware: 모델명(예 CKAS.S5ALC.KR) 또는 이미지 ID", "firmware: model code (e.g. CKAS.S5ALC.KR) or image ID"))
	image := fs.String("image", "", display.Text("firmware: 받아 둔 .lgk 이미지 사용 (없으면 릴리스에서 받음)", "firmware: use a local .lgk image (otherwise download from the release)"))
	cmd := ""
	if len(args) > 0 && args[0] != "" && args[0][0] != '-' {
		cmd, args = args[0], args[1:]
	}
	var id string
	if len(args) > 0 && args[0] != "" && args[0][0] != '-' {
		id, args = args[0], args[1:]
	}
	if err := fs.Parse(args); err != nil {
		return err
	}
	switch cmd {
	case "version":
		fmt.Println(version)
		return nil
	case "list":
		list, err := drives.List()
		if err != nil {
			return err
		}
		for _, d := range list {
			st := job.ReadStick(d.Mount)
			fmt.Printf(display.Text("%s\t%s\t%s\t%s\t%s\tUSB의 업데이트: %s %s\tsize=%d\n", "%s\t%s\t%s\t%s\t%s\tUSB update: %s %s\tsize=%d\n"), d.ID, d.Mount, d.FS, drives.Bytes(d.Size), d.Model, st.State, st.Release+st.Problem, d.Size)
		}
		return nil
	case "check":
		d, err := drives.Find(id)
		if err != nil {
			return err
		}
		fail := false
		for _, f := range drives.Check(d) {
			fmt.Printf("[%s] %s: %s\n", f.Status, f.Item, f.Message)
			fail = fail || f.Status == drives.Fail
		}
		st := job.ReadStick(d.Mount)
		fmt.Printf(display.Text("업데이트 파일: %s %s%s\n", "Update: %s %s%s\n"), st.State, st.Release, st.Problem)
		if fail {
			return fmt.Errorf("%s", display.Text("문제가 있습니다", "Check failed"))
		}
		return nil
	case "write":
		d, err := drives.Find(id)
		if err != nil {
			return err
		}
		if d.Mount == "" || d.FS != "FAT32" {
			return fmt.Errorf(display.Text("FAT32로 마운트된 USB가 아닙니다 (%s)", "USB not mounted as FAT32 (%s)"), d.FS)
		}
		z := *zipFile
		if z == "" {
			ctx, cancel := context.WithTimeout(context.Background(), 30*time.Minute)
			defer cancel()
			rel, err := release.Latest(ctx)
			if err != nil {
				return err
			}
			if z, err = rel.Fetch(ctx, "revia-usb-update.zip", filepath.Join(os.TempDir(), "revia-usb-tool", rel.Version), nil); err != nil {
				return err
			}
		}
		_, err = job.Write(z, d.Mount, func(s string) { fmt.Println(s) }, nil)
		return err
	case "firmware":
		if id == "list" {
			for _, v := range firmware.Options() {
				fmt.Printf("%s\t%s\t%s\n", v.Model, v.Label, v.Asset)
			}
			return nil
		}
		if !*yes || *kind == "" {
			return fmt.Errorf("%s", display.Text("firmware는 --kind <모델명 또는 이미지 ID>와 --yes가 필요합니다. SD카드의 upgrade.lgk만 바꿉니다", "firmware needs --kind <model code or image ID> and --yes. Only upgrade.lgk on the SD card is replaced."))
		}
		v, err := firmware.Get(*kind)
		if err != nil {
			return err
		}
		fmt.Fprintln(os.Stderr, display.Text("설치 전 최신 순정 내비 펌웨어로 업데이트할 것을 권장합니다. 전체 이미지 설치로 펌웨어가 바뀔 수 있으니 차량 화면에서 설치할 버전을 확인하세요.", "We recommend updating to the latest factory navigation firmware first. This full image can change the firmware. Check the proposed version on the head unit."))
		d, err := drives.Find(id)
		if err != nil {
			return err
		}
		ctx, cancel := context.WithTimeout(context.Background(), time.Hour)
		defer cancel()
		task := firmware.CardJob{Latest: release.Latest, Find: drives.Find, Log: func(s string) { fmt.Println(s) }}
		return task.Run(ctx, d, v, *image)
	case "format":
		if !*yes || *size <= 0 {
			return fmt.Errorf("%s", display.Text("포맷은 USB의 모든 파일을 지웁니다. list로 디스크를 확인하고 그 크기를 --size로, 그리고 --yes를 붙이세요", "Formatting erases all USB files. Verify with list, then provide --size and --yes."))
		}
		d, err := drives.Find(id)
		if err != nil {
			return err
		}
		fmt.Printf(display.Text("포맷: %s %s %s (%s)\n", "Format: %s %s %s (%s)\n"), d.ID, d.Model, d.Name, drives.Bytes(d.Size))
		// FormatWithProgress refuses unless the disk still has the size the caller saw (a re-plugged stick can take the id)
		if err := drives.FormatWithProgress(d.ID, *size, func(_ float64, step string) { fmt.Println(step) }); err != nil {
			return err
		}
		fmt.Println(display.Text("FAT32 포맷 완료:", "FAT32 format complete:"), d.ID)
		return nil
	case "eject":
		d, err := drives.Find(id)
		if err != nil {
			return err
		}
		return drives.Eject(d)
	case "":
	default:
		return fmt.Errorf(display.Text("모르는 명령: %s", "Unknown command: %s"), cmd)
	}

	if !elevated() {
		return relaunchElevated(os.Args[1:])
	}
	note := ""
	if exe, err := selfupdate.Executable(); err == nil {
		selfupdate.Cleanup(exe)
		if !*noUpdate {
			if n, restart := selfUpdate(exe); restart {
				return start(exe, os.Args[1:])
			} else {
				note = n
			}
		}
	}
	open := openBrowser
	if *noBrowser {
		open = nil
	}
	srv := ui.New(ui.Options{Version: version, Update: note, Open: open})
	if *browser || *noBrowser || !hasWindow {
		return srv.Serve()
	}
	url, err := srv.Start()
	if err != nil {
		return err
	}
	go func() { <-srv.Quit(); closeWindow() }()
	if err := runWindow(url, display.Text("REVIA USB · SD 만들기", "REVIA USB · SD Creator"), func() bool { return !srv.Busy() }); err == errNoWindow {
		return srv.Browse(url) // Windows without the WebView2 runtime
	} else if err != nil {
		return err
	}
	srv.Close()
	return nil
}

var errNoWindow = errors.New(display.Text("이 컴퓨터에서는 자체 창을 열 수 없습니다 (WebView2 런타임 없음)", "Cannot open window (WebView2 runtime missing)"))

// selfUpdate replaces the program with a newer release build; restart says to start the new one.
func selfUpdate(exe string) (string, bool) {
	ctx, cancel := context.WithTimeout(context.Background(), 2*time.Minute)
	defer cancel()
	rel, err := selfupdate.Newer(ctx, version)
	if err != nil {
		return display.Text("자기 업데이트 확인 실패: ", "Tool update check failed: ") + err.Error(), false
	}
	if rel == nil {
		return "", false
	}
	fmt.Println(display.Text("새 버전", "Version"), rel.Version, display.Text("으로 업데이트합니다…", " — updating…"))
	if _, err := selfupdate.Apply(ctx, rel, exe); err != nil {
		return display.Text("새 버전 ", "Version ") + rel.Version + display.Text(" 업데이트 실패: ", " update failed: ") + err.Error(), false
	}
	return "", true
}

func start(exe string, args []string) error {
	c := exec.Command(exe, append(args, "--no-update")...)
	c.Stdout, c.Stderr = os.Stdout, os.Stderr
	return c.Start()
}

func openBrowser(url string) error {
	switch runtime.GOOS {
	case "darwin":
		return exec.Command("open", url).Start()
	case "windows":
		return exec.Command("rundll32", "url.dll,FileProtocolHandler", url).Start()
	}
	return exec.Command("xdg-open", url).Start()
}
