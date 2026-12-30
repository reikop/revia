// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package ui

import (
	"github.com/reikop/revia/installer/usb-tool/internal/display"
	"regexp"
)

// Expand bilingual labels in the embedded template before any drive data is rendered.
var labels = regexp.MustCompile("\u27e6([^|⟧]*)\\|([^⟧]*)⟧")
var localPage = renderPage(display.Korean)

func renderPage(korean bool) []byte {
	slot := []byte("$2")
	if korean {
		slot = []byte("$1")
	}
	return labels.ReplaceAll(page, slot)
}
