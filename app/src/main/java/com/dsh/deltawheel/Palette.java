package com.dsh.deltawheel;

import android.graphics.Color;
final class Palette {
    static final int ACCENT = -871334;
    static final int ACCENT_DEEP = -14017011;
    static final int ACCENT_INK = -14609146;
    static final int BG = -16249589;
    static final int DANGER = -1997208;
    static final int[] KIND_COLORS = {-3570129, -4631491, -13727368, -12882786, -8873925, -7970648, -3118276, -13657466, -7707725, -12551752, -5672891, -6006134, -8418197};
    static final int OUTLINE = -14075343;
    static final int SURFACE = -15656426;
    static final int SURFACE_HIGH = -15260899;
    static final int TEXT = -1116945;
    static final int TEXT_DIM = -7101285;
    static final int TEXT_FAINT = -9864078;

    private Palette() {
    }

    static int kindColor(int i) {
        if (i >= 0) {
            int[] iArr = KIND_COLORS;
            if (i < iArr.length) {
                return iArr[i];
            }
        }
        return KIND_COLORS[0];
    }

    static int shade(int i, float f) {
        return Color.argb(Color.alpha(i), Math.min(255, Math.round(Color.red(i) * f)), Math.min(255, Math.round(Color.green(i) * f)), Math.min(255, Math.round(Color.blue(i) * f)));
    }
}
