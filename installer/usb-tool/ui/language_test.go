// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package ui

import (
	"strings"
	"testing"
	"unicode"
)

func TestPageLanguages(t *testing.T) {
	for _, lang := range []struct {
		ko    bool
		token string
	}{{true, "포맷"}, {false, "FORMAT"}} {
		html := string(renderPage(lang.ko))
		if strings.ContainsAny(html, "⟦⟧") || strings.IndexFunc(html, func(c rune) bool { return unicode.Is(unicode.Hangul, c) }) >= 0 != lang.ko {
			t.Fatal("incorrect page language")
		}
		for _, required := range []string{"<b>" + lang.token + "</b>", "trim() !== \"" + lang.token + "\"", "confirm:\"" + lang.token + "\""} {
			if !strings.Contains(html, required) {
				t.Error(required)
			}
		}
	}
}
