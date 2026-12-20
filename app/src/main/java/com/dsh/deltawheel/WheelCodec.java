package com.dsh.deltawheel;

import android.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.CRC32;
public final class WheelCodec {
    private static final String PREFIX = "DFW1-";
    private static final int VERSION = 1;

    public static final class Decoded {
        public final Set<String> enabledOperators;
        public final Set<String> enabledWeapons;
        public final Map<String, Float> operatorWeights;
        public final Map<String, Float> weaponWeights;

        Decoded(Set<String> set, Set<String> set2, Map<String, Float> map, Map<String, Float> map2) {
            this.enabledWeapons = set;
            this.enabledOperators = set2;
            this.weaponWeights = map;
            this.operatorWeights = map2;
        }
    }

    private WheelCodec() {
    }

    public static String encode(Set<String> set, Set<String> set2, Map<String, Float> map, Map<String, Float> map2) {
        List<Weapon> listCreateAll = WeaponData.createAll();
        List<Operator> listCreateAll2 = OperatorData.createAll();
        int i = 1;
        int size = listCreateAll.size() + 1 + listCreateAll2.size();
        byte[] bArr = new byte[size + 4];
        bArr[0] = 1;
        for (Weapon weapon : listCreateAll) {
            bArr[i] = (byte) weightByte(set.contains(weapon.name), weightOf(map, weapon.name));
            i++;
        }
        for (Operator operator : listCreateAll2) {
            bArr[i] = (byte) weightByte(set2.contains(operator.name), weightOf(map2, operator.name));
            i++;
        }
        CRC32 crc32 = new CRC32();
        crc32.update(bArr, 0, size);
        long value = crc32.getValue();
        for (int i2 = 0; i2 < 4; i2++) {
            bArr[size + i2] = (byte) (value >>> (24 - (i2 << 3)));
        }
        return PREFIX + Base64.encodeToString(bArr, 11);
    }

    public static Decoded decode(String str) {
        byte[] bArrDecode;
        if (str == null) {
            throw new IllegalArgumentException("调试码为空");
        }
        String strReplaceAll = str.replaceAll("\\s+", "");
        if (strReplaceAll.regionMatches(true, 0, PREFIX, 0, 5)) {
            strReplaceAll = strReplaceAll.substring(5);
        }
        if (strReplaceAll.isEmpty()) {
            throw new IllegalArgumentException("调试码为空");
        }
        int i = 1;
        try {
            try {
                bArrDecode = Base64.decode(strReplaceAll, 11);
            } catch (IllegalArgumentException unused) {
                throw new IllegalArgumentException("调试码格式不正确");
            }
        } catch (IllegalArgumentException unused2) {
            bArrDecode = Base64.decode(strReplaceAll, 1);
        }
        List<Weapon> listCreateAll = WeaponData.createAll();
        List<Operator> listCreateAll2 = OperatorData.createAll();
        int size = listCreateAll.size() + 1 + listCreateAll2.size();
        if (bArrDecode.length != size + 4) {
            throw new IllegalArgumentException("调试码长度或数据版本不匹配");
        }
        if ((bArrDecode[0] & 255) != 1) {
            throw new IllegalArgumentException("调试码版本不支持");
        }
        CRC32 crc32 = new CRC32();
        crc32.update(bArrDecode, 0, size);
        long value = crc32.getValue();
        long j = 0;
        for (int i2 = 0; i2 < 4; i2++) {
            j = (j << 8) | (((long) bArrDecode[size + i2]) & 255);
        }
        if (value != j) {
            throw new IllegalArgumentException("调试码校验失败");
        }
        HashSet hashSet = new HashSet();
        HashSet hashSet2 = new HashSet();
        Map<String, Float> mapDefaultWeights = defaultWeights(listCreateAll);
        Map<String, Float> mapDefaultWeightsOperators = defaultWeightsOperators(listCreateAll2);
        for (Weapon weapon : listCreateAll) {
            int i3 = i + 1;
            int i4 = bArrDecode[i] & 255;
            if (i4 != 0) {
                if (i4 < 10 || i4 > 100) {
                    throw new IllegalArgumentException("武器权重值非法");
                }
                hashSet.add(weapon.name);
                mapDefaultWeights.put(weapon.name, Float.valueOf(i4 / 10.0f));
            }
            i = i3;
        }
        for (Operator operator : listCreateAll2) {
            int i5 = i + 1;
            int i6 = bArrDecode[i] & 255;
            if (i6 != 0) {
                if (i6 < 10 || i6 > 100) {
                    throw new IllegalArgumentException("干员权重值非法");
                }
                hashSet2.add(operator.name);
                mapDefaultWeightsOperators.put(operator.name, Float.valueOf(i6 / 10.0f));
            }
            i = i5;
        }
        return new Decoded(hashSet, hashSet2, mapDefaultWeights, mapDefaultWeightsOperators);
    }

    private static int weightByte(boolean z, float f) {
        if (z) {
            return Math.max(10, Math.min(100, Math.round(WheelConfig.clampWeight(f) * 10.0f)));
        }
        return 0;
    }

    private static float weightOf(Map<String, Float> map, String str) {
        Float f = map == null ? null : map.get(str);
        if (f == null) {
            return 1.0f;
        }
        return f.floatValue();
    }

    private static Map<String, Float> defaultWeights(List<Weapon> list) {
        HashMap map = new HashMap();
        Iterator<Weapon> it = list.iterator();
        while (it.hasNext()) {
            map.put(it.next().name, Float.valueOf(1.0f));
        }
        return map;
    }

    private static Map<String, Float> defaultWeightsOperators(List<Operator> list) {
        HashMap map = new HashMap();
        Iterator<Operator> it = list.iterator();
        while (it.hasNext()) {
            map.put(it.next().name, Float.valueOf(1.0f));
        }
        return map;
    }
}
