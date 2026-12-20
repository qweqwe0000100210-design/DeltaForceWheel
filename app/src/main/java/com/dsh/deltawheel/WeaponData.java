package com.dsh.deltawheel;

import java.util.ArrayList;
import java.util.List;
public final class WeaponData {
    public static final int FILTER_ALL = 0;
    public static final int FILTER_ASSAULT = 4;
    public static final int FILTER_BATTLE = 5;
    public static final int FILTER_LMG = 2;
    public static final int FILTER_MARKSMAN = 6;
    public static final int FILTER_PISTOL = 9;
    public static final int FILTER_RIFLES = 1;
    public static final int FILTER_SHOTGUN = 8;
    public static final int FILTER_SMG = 3;
    public static final int FILTER_SNIPER = 7;
    public static final int FILTER_SPECIAL = 10;
    public static final int[] CATEGORY_FILTERS = {4, 5, 3, 2};
    public static final int[] ALL_CATEGORY_FILTERS = {4, 5, 6, 7, 3, 2, 8, 9, 10};

    private WeaponData() {
    }

    public static List<Weapon> createAll() {
        ArrayList arrayList = new ArrayList(69);
        add(arrayList, "AN94", "突击步枪", 0);
        add(arrayList, "AK-12", "突击步枪", 0);
        add(arrayList, "AKM", "突击步枪", 0);
        add(arrayList, "AKS-74U", "突击步枪", 0);
        add(arrayList, "AR57", "突击步枪", 0);
        add(arrayList, "AS Val", "突击步枪", 0);
        add(arrayList, "AUG", "突击步枪", 0);
        add(arrayList, "CAR-15", "突击步枪", 0);
        add(arrayList, "K416", "突击步枪", 0);
        add(arrayList, "K437", "突击步枪", 0);
        add(arrayList, "KC17", "突击步枪", 0);
        add(arrayList, "M16A4", "突击步枪", 0);
        add(arrayList, "M4A1", "突击步枪", 0);
        add(arrayList, "MCX LT", "突击步枪", 0);
        add(arrayList, "MDR", "突击步枪", 0);
        add(arrayList, "MK47", "突击步枪", 0);
        add(arrayList, "PTR-32", "突击步枪", 0);
        add(arrayList, "QBZ95-1", "突击步枪", 0);
        add(arrayList, "RM277", "突击步枪", 0);
        add(arrayList, "SG552", "突击步枪", 0);
        add(arrayList, "腾龙", "突击步枪", 0);
        add(arrayList, "ASh-12", "战斗步枪", 1);
        add(arrayList, "G3", "战斗步枪", 1);
        add(arrayList, "M7", "战斗步枪", 1);
        add(arrayList, "SCAR-H", "战斗步枪", 1);
        add(arrayList, "M14", "射手步枪", 2);
        add(arrayList, "Mini-14", "射手步枪", 2);
        add(arrayList, "PSG-1", "射手步枪", 2);
        add(arrayList, "SKS", "射手步枪", 2);
        add(arrayList, "SR-25", "射手步枪", 2);
        add(arrayList, "SR9", "射手步枪", 2);
        add(arrayList, "SVCH", "射手步枪", 2);
        add(arrayList, "VSS", "射手步枪", 2);
        add(arrayList, "杠杆式步枪", "射手步枪", 2);
        add(arrayList, "AWM", "狙击步枪", 3);
        add(arrayList, "M82", "狙击步枪", 3);
        add(arrayList, "M700", "狙击步枪", 3);
        add(arrayList, "R93", "狙击步枪", 3);
        add(arrayList, "SV-98", "狙击步枪", 3);
        add(arrayList, "SVD", "狙击步枪", 3);
        add(arrayList, "MP5", "冲锋枪", 4);
        add(arrayList, "MP7", "冲锋枪", 4);
        add(arrayList, "P90", "冲锋枪", 4);
        add(arrayList, "QCQ171", "冲锋枪", 4);
        add(arrayList, "SMG-45", "冲锋枪", 4);
        add(arrayList, "SR-3M", "冲锋枪", 4);
        add(arrayList, "UZI", "冲锋枪", 4);
        add(arrayList, "Vector", "冲锋枪", 4);
        add(arrayList, "MK4", "冲锋枪", 4);
        add(arrayList, "汤姆逊", "冲锋枪", 4);
        add(arrayList, "野牛", "冲锋枪", 4);
        add(arrayList, "勇士", "冲锋枪", 4);
        add(arrayList, "M249", "轻机枪", 5);
        add(arrayList, "M250", "轻机枪", 5);
        add(arrayList, "PKM", "轻机枪", 5);
        add(arrayList, "QJB201", "轻机枪", 5);
        add(arrayList, "FS-12", "霰弹枪", 10);
        add(arrayList, "M1014", "霰弹枪", 10);
        add(arrayList, "M870", "霰弹枪", 10);
        add(arrayList, "S12K", "霰弹枪", 10);
        add(arrayList, "725双管霰弹枪", "霰弹枪", 10);
        add(arrayList, "G18", "手枪", 11);
        add(arrayList, "G17", "手枪", 11);
        add(arrayList, "93R", "手枪", 11);
        add(arrayList, "M1911", "手枪", 11);
        add(arrayList, "QSZ92G", "手枪", 11);
        add(arrayList, "沙漠之鹰", "手枪", 11);
        add(arrayList, ".357左轮", "手枪", 11);
        add(arrayList, "复合弓", "特殊武器", 12);
        return arrayList;
    }

    private static void add(List<Weapon> list, String str, String str2, int i) {
        list.add(new Weapon(str, str2, i));
    }

    public static List<Weapon> filter(List<Weapon> list, int i) {
        ArrayList arrayList = new ArrayList();
        for (Weapon weapon : list) {
            boolean zIsRifle = false;
            switch (i) {
                case 1:
                    zIsRifle = weapon.isRifle();
                    break;
                case 2:
                    if (weapon.kind == 5) {
                        zIsRifle = true;
                    }
                    break;
                case 3:
                    if (weapon.kind == 4) {
                        zIsRifle = true;
                    }
                    break;
                case 4:
                    if (weapon.kind == 0) {
                        zIsRifle = true;
                    }
                    break;
                case 5:
                    if (weapon.kind == 1) {
                        zIsRifle = true;
                    }
                    break;
                case 6:
                    if (weapon.kind == 2) {
                        zIsRifle = true;
                    }
                    break;
                case 7:
                    if (weapon.kind == 3) {
                        zIsRifle = true;
                    }
                    break;
                case 8:
                    if (weapon.kind == 10) {
                        zIsRifle = true;
                    }
                    break;
                case 9:
                    if (weapon.kind == 11) {
                        zIsRifle = true;
                    }
                    break;
                case 10:
                    if (weapon.kind == 12) {
                        zIsRifle = true;
                    }
                    break;
                default:
                    zIsRifle = true;
                    break;
            }
            if (zIsRifle) {
                arrayList.add(weapon);
            }
        }
        return arrayList;
    }

    public static String filterName(int i) {
        switch (i) {
            case 1:
                return "步枪";
            case 2:
                return "机枪";
            case 3:
                return "冲锋枪";
            case 4:
                return "突击步枪";
            case 5:
                return "战斗步枪";
            case 6:
                return "射手步枪";
            case 7:
                return "狙击步枪";
            case 8:
                return "霰弹枪";
            case 9:
                return "手枪";
            case 10:
                return "特殊武器";
            default:
                return "全部";
        }
    }
}
