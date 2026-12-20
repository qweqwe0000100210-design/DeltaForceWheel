package com.dsh.deltawheel;
public final class CategoryItem extends WheelItem {
    public final int filter;

    public CategoryItem(String str, int i, float f, int i2) {
        super(str, "类型", i, f);
        this.filter = i2;
    }
}
