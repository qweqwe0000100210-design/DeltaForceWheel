package com.dsh.deltawheel;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
public final class WheelConfig {
    private static final String KEY_OPERATORS = "enabled_operators";
    private static final String KEY_OPERATOR_WEIGHTS = "operator_weights";
    private static final String KEY_WEAPONS = "enabled_weapons";
    private static final String KEY_WEAPON_WEIGHTS = "weapon_weights";
    private static final String PREFS = "delta_wheel_config";

    private WheelConfig() {
    }

    public static Set<String> getEnabledWeaponNames(Context context) {
        return readSet(context, KEY_WEAPONS, defaultWeaponNames(), allWeaponNames());
    }

    public static Set<String> getEnabledOperatorNames(Context context) {
        return readSet(context, KEY_OPERATORS, defaultOperatorNames(), allOperatorNames());
    }

    public static Map<String, Float> getWeaponWeights(Context context) {
        return readWeights(context, KEY_WEAPON_WEIGHTS, allWeaponNames());
    }

    public static Map<String, Float> getOperatorWeights(Context context) {
        return readWeights(context, KEY_OPERATOR_WEIGHTS, allOperatorNames());
    }

    public static void save(Context context, Set<String> set, Set<String> set2) {
        context.getSharedPreferences(PREFS, 0).edit().putStringSet(KEY_WEAPONS, new HashSet(set)).putStringSet(KEY_OPERATORS, new HashSet(set2)).apply();
    }

    public static void saveWeights(Context context, Map<String, Float> map, Map<String, Float> map2) {
        context.getSharedPreferences(PREFS, 0).edit().putStringSet(KEY_WEAPON_WEIGHTS, serializeWeights(map, allWeaponNames())).putStringSet(KEY_OPERATOR_WEIGHTS, serializeWeights(map2, allOperatorNames())).apply();
    }

    public static String signature(Set<String> set, Set<String> set2, Map<String, Float> map, Map<String, Float> map2) {
        return "W:" + signatureOf(set, map) + "|O:" + signatureOf(set2, map2);
    }

    public static String currentSignature(Context context) {
        return signature(getEnabledWeaponNames(context), getEnabledOperatorNames(context), getWeaponWeights(context), getOperatorWeights(context));
    }

    public static Set<String> defaultWeaponNames() {
        List<Weapon> listCreateAll = WeaponData.createAll();
        HashSet hashSet = new HashSet();
        for (int i : WeaponData.CATEGORY_FILTERS) {
            Iterator<Weapon> it = WeaponData.filter(listCreateAll, i).iterator();
            while (it.hasNext()) {
                hashSet.add(it.next().name);
            }
        }
        return hashSet;
    }

    public static Set<String> defaultOperatorNames() {
        return allOperatorNames();
    }

    public static Set<String> allWeaponNames() {
        HashSet hashSet = new HashSet();
        Iterator<Weapon> it = WeaponData.createAll().iterator();
        while (it.hasNext()) {
            hashSet.add(it.next().name);
        }
        return hashSet;
    }

    public static Set<String> allOperatorNames() {
        HashSet hashSet = new HashSet();
        Iterator<Operator> it = OperatorData.createAll().iterator();
        while (it.hasNext()) {
            hashSet.add(it.next().name);
        }
        return hashSet;
    }

    public static float clampWeight(float f) {
        if (Float.isNaN(f)) {
            return 1.0f;
        }
        return Math.round(Math.max(1.0f, Math.min(10.0f, f)) * 10.0f) / 10.0f;
    }

    private static Set<String> readSet(Context context, String str, Set<String> set, Set<String> set2) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        Set<String> stringSet = sharedPreferences.getStringSet(str, null);
        if (stringSet == null) {
            HashSet hashSet = new HashSet(set);
            sharedPreferences.edit().putStringSet(str, new HashSet(hashSet)).apply();
            return hashSet;
        }
        HashSet hashSet2 = new HashSet(stringSet);
        if (!hashSet2.retainAll(set2)) {
            return hashSet2;
        }
        sharedPreferences.edit().putStringSet(str, new HashSet(hashSet2)).apply();
        return hashSet2;
    }

    private static Map<String, Float> readWeights(Context context, String str, Set<String> set) {
        HashMap map = new HashMap();
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            map.put(it.next(), Float.valueOf(1.0f));
        }
        Set<String> stringSet = context.getSharedPreferences(PREFS, 0).getStringSet(str, null);
        if (stringSet != null) {
            for (String str2 : stringSet) {
                int iLastIndexOf = str2.lastIndexOf(61);
                if (iLastIndexOf > 0 && iLastIndexOf < str2.length() - 1) {
                    String strSubstring = str2.substring(0, iLastIndexOf);
                    if (set.contains(strSubstring)) {
                        try {
                            map.put(strSubstring, Float.valueOf(clampWeight(Float.parseFloat(str2.substring(iLastIndexOf + 1)))));
                        } catch (NumberFormatException unused) {
                        }
                    }
                }
            }
        }
        return map;
    }

    private static Set<String> serializeWeights(Map<String, Float> map, Set<String> set) {
        HashSet hashSet = new HashSet();
        for (String str : set) {
            Float f = map.get(str);
            hashSet.add(str + "=" + String.format(Locale.US, "%.1f", Float.valueOf(f == null ? 1.0f : clampWeight(f.floatValue()))));
        }
        return hashSet;
    }

    private static String signatureOf(Set<String> set, Map<String, Float> map) {
        ArrayList<String> arrayList = new ArrayList(set);
        Collections.sort(arrayList);
        StringBuilder sb = new StringBuilder();
        for (String str : arrayList) {
            Float f = map.get(str);
            float fClampWeight = f == null ? 1.0f : clampWeight(f.floatValue());
            sb.append(str);
            sb.append('=');
            sb.append(String.format(Locale.US, "%.1f", Float.valueOf(fClampWeight)));
            sb.append((char) 31);
        }
        return sb.toString();
    }
}
