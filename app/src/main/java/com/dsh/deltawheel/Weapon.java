package com.dsh.deltawheel;
public final class Weapon extends WheelItem {
    public static final int KIND_ASSAULT = 0;
    public static final int KIND_BATTLE = 1;
    public static final int KIND_LMG = 5;
    public static final int KIND_MARKSMAN = 2;
    public static final int KIND_PISTOL = 11;
    public static final int KIND_SHOTGUN = 10;
    public static final int KIND_SMG = 4;
    public static final int KIND_SNIPER = 3;
    public static final int KIND_SPECIAL = 12;

    public Weapon(String str, String str2, int i) {
        super(str, str2, i);
    }

    public Weapon(String str, String str2, int i, float f) {
        super(str, str2, i, f);
    }

    @Override // com.dsh.deltawheel.WheelItem
    public boolean isRifle() {
        return this.kind <= 3;
    }
}
