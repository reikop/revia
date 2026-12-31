// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

import android.graphics.Paint;
import android.graphics.Typeface;

/** A Paint whose colour goes through the current theme (Theme.map): the renderers keep their N palette literals and
 *  every other theme is a remap; N maps every colour to itself. Bitmaps and shaders are not remapped. */
final class ThemedPaint extends Paint {
    static volatile Typeface normal,bold;
    ThemedPaint(int flags){super(flags);}
    @Override public Typeface setTypeface(Typeface face){
        Typeface chosen=face==Typeface.DEFAULT?normal:face==Typeface.DEFAULT_BOLD?bold:null;
        return super.setTypeface(chosen!=null?chosen:face);
    }
    void previewFace(Typeface face){super.setTypeface(face);}
    @Override public void setColor(int color){super.setColor(Theme.current().map(color));}
    /** A colour that must not be remapped (a theme swatch in the settings list). */
    void setRawColor(int color){super.setColor(color);}
}
