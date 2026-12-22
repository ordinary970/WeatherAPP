package com.wujiawei.weather.util;

/**
 * 城市查重的归一化比较。
 * 背景：GeoNames 同一城市在不同结果里名称写法不一致——
 * 预置库写"长沙/湖南省"，搜索结果可能是"长沙市/湖南"，
 * 逐字比较会漏判导致重复添加。归一化规则：
 *   城市名去尾部"市"；行政区去尾部"省"/"市"。
 */
public final class CityMatcher {

    private CityMatcher() { }

    /** 城市名归一化："长沙市"→"长沙"，"深圳"→"深圳"。 */
    public static String normalizeName(String name) {
        if (name == null) {
            return "";
        }
        return name.endsWith("市") && name.length() > 2
                ? name.substring(0, name.length() - 1) : name;
    }

    /** 行政区归一化："湖南省"→"湖南"，"重庆市"→"重庆"，"广西壮族自治区"→保留原样。 */
    public static String normalizeAdmin(String admin) {
        if (admin == null) {
            return "";
        }
        if (admin.endsWith("省") || admin.endsWith("市")) {
            return admin.substring(0, admin.length() - 1);
        }
        return admin;
    }

    /** 两城市是否为同一城市：归一化后城市名与行政区都相等。 */
    public static boolean sameCity(String nameA, String adminA, String nameB, String adminB) {
        return normalizeName(nameA).equals(normalizeName(nameB))
                && normalizeAdmin(adminA).equals(normalizeAdmin(adminB));
    }
}
