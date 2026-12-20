package com.dsh.deltawheel;

import java.util.ArrayList;
import java.util.List;
public final class OperatorData {
    public static final int[] CATEGORY_FILTERS = {1, 2, 3, 4};
    public static final int FILTER_ALL = 0;
    public static final int FILTER_ASSAULT = 1;
    public static final int FILTER_ENGINEER = 3;
    public static final int FILTER_RECON = 4;
    public static final int FILTER_SUPPORT = 2;

    private OperatorData() {
    }

    public static List<Operator> createAll() {
        ArrayList arrayList = new ArrayList(18);
        add(arrayList, "红狼", "突击", 6);
        add(arrayList, "威龙", "突击", 6);
        add(arrayList, "无名", "突击", 6);
        add(arrayList, "疾风", "突击", 6);
        add(arrayList, "野火", "突击", 6);
        add(arrayList, "蜂医", "支援", 7);
        add(arrayList, "蛊", "支援", 7);
        add(arrayList, "蝶", "支援", 7);
        add(arrayList, "旅人", "支援", 7);
        add(arrayList, "比特", "工程", 8);
        add(arrayList, "牧羊人", "工程", 8);
        add(arrayList, "深蓝", "工程", 8);
        add(arrayList, "乌鲁鲁", "工程", 8);
        add(arrayList, "液氮", "工程", 8);
        add(arrayList, "骇爪", "侦察", 9);
        add(arrayList, "露娜", "侦察", 9);
        add(arrayList, "银翼", "侦察", 9);
        add(arrayList, "回声", "侦察", 9);
        return arrayList;
    }

    private static void add(List<Operator> list, String str, String str2, int i) {
        list.add(new Operator(str, str2, i));
    }

    public static List<Operator> filter(List<Operator> list, int i) {
        ArrayList arrayList = new ArrayList();
        for (Operator operator : list) {
            if (i != 1) {
                if (i != 2) {
                    if (i == 3) {
                        if (operator.kind == 8) {
                            arrayList.add(operator);
                        }
                    } else if (i != 4 || operator.kind == 9) {
                        arrayList.add(operator);
                    }
                } else if (operator.kind == 7) {
                    arrayList.add(operator);
                }
            } else if (operator.kind == 6) {
                arrayList.add(operator);
            }
        }
        return arrayList;
    }

    public static String filterName(int i) {
        if (i == 1) {
            return "突击";
        }
        if (i == 2) {
            return "支援";
        }
        if (i == 3) {
            return "工程";
        }
        if (i == 4) {
            return "侦察";
        }
        return "全部";
    }
}
