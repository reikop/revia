//go:build !windows

// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package display

import (
	"os"
	"os/exec"
	"runtime"
	"strings"
)

func systemKorean() bool {
	if runtime.GOOS == "darwin" {
		if out, err := exec.Command("/usr/bin/defaults", "read", "-g", "AppleLanguages").Output(); err == nil {
			return strings.HasPrefix(strings.TrimLeft(string(out), "( \t\r\n\""), "ko")
		}
	}
	for _, k := range []string{"LC_ALL", "LC_MESSAGES", "LANG"} {
		if v := os.Getenv(k); v != "" {
			return strings.HasPrefix(v, "ko")
		}
	}
	return false
}
