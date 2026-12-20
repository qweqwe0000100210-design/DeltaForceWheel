package com.dsh.deltawheel;
public class WheelItem {
    public final int kind;
    public final String name;
    public final String type;
    public final float weight;

    public boolean isRifle() {
        return false;
    }

    public WheelItem(String str, String str2, int i) {
        this(str, str2, i, 1.0f);
    }

    public WheelItem(String str, String str2, int i, float f) {
        this.name = str;
        this.type = str2;
        this.kind = i;
        this.weight = Math.max(1.0E-4f, f);
    }
}
