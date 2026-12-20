package com.dsh.deltawheel;
public final class Operator extends WheelItem {
    public static final int KIND_ASSAULT = 6;
    public static final int KIND_ENGINEER = 8;
    public static final int KIND_RECON = 9;
    public static final int KIND_SUPPORT = 7;

    public Operator(String str, String str2, int i) {
        super(str, str2, i);
    }

    public Operator(String str, String str2, int i, float f) {
        super(str, str2, i, f);
    }
}
