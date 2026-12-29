// REVIA © 2026 reikop — https://github.com/reikop/revia
// GPL-3.0-only with section 7(b) terms in ATTRIBUTION.md.

// Package display selects the tool's UI language once per process.
package display

import (
	"os"
	"strings"
)

var Korean = choose()

func choose() bool {
	if v := os.Getenv("REVIA_LANG"); v != "" {
		return strings.HasPrefix(strings.ToLower(v), "ko")
	}
	return systemKorean()
}
func Text(ko, en string) string {
	if Korean {
		return ko
	}
	return en
}
