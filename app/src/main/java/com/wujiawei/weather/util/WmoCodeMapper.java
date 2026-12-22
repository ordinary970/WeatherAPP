package com.wujiawei.weather.util;

import java.util.Map;

/**
 * WMO 4677 天气码 → 中文描述 + 分类。
 * Open-Meteo 只给 0-99 的整数码，中文文案与图标语义完全由这张映射表决定；
 * 映射表是纯静态数据，配合单测覆盖每个码段。
 */
public final class WmoCodeMapper {

    /** 天气大类：背景切换与图标选型按大类走，不逐码判断。 */
    public enum Category {
        CLEAR, PARTLY_CLOUDY, CLOUDY, FOG, DRIZZLE, RAIN, SNOW, THUNDER, UNKNOWN
    }

    private static final Map<Integer, String> DESC = Map.ofEntries(
            Map.entry(0, "晴"),
            Map.entry(1, "晴间多云"),
            Map.entry(2, "多云"),
            Map.entry(3, "阴"),
            Map.entry(45, "有雾"),
            Map.entry(48, "冻雾"),
            Map.entry(51, "轻毛毛雨"),
            Map.entry(53, "毛毛雨"),
            Map.entry(55, "浓毛毛雨"),
            Map.entry(56, "轻冻毛毛雨"),
            Map.entry(57, "冻毛毛雨"),
            Map.entry(61, "小雨"),
            Map.entry(63, "中雨"),
            Map.entry(65, "大雨"),
            Map.entry(66, "轻冻雨"),
            Map.entry(67, "冻雨"),
            Map.entry(71, "小雪"),
            Map.entry(73, "中雪"),
            Map.entry(75, "大雪"),
            Map.entry(77, "雪粒"),
            Map.entry(80, "小阵雨"),
            Map.entry(81, "阵雨"),
            Map.entry(82, "强阵雨"),
            Map.entry(85, "小阵雪"),
            Map.entry(86, "大阵雪"),
            Map.entry(95, "雷阵雨"),
            Map.entry(96, "雷阵雨伴冰雹"),
            Map.entry(99, "强雷阵雨伴冰雹")
    );

    private WmoCodeMapper() { }

    /** 中文描述；未收录的码返回"未知天气"而不是抛异常，保证界面永不崩。 */
    public static String desc(int code) {
        return DESC.getOrDefault(code, "未知天气");
    }

    /** 大类划分；未知码归入 UNKNOWN，背景回退到默认色。 */
    public static Category category(int code) {
        switch (code) {
            case 0:
            case 1:
                return Category.CLEAR;
            case 2:
                return Category.PARTLY_CLOUDY;
            case 3:
                return Category.CLOUDY;
            case 45:
            case 48:
                return Category.FOG;
            case 51:
            case 53:
            case 55:
            case 56:
            case 57:
                return Category.DRIZZLE;
            case 61:
            case 63:
            case 65:
            case 66:
            case 67:
            case 80:
            case 81:
            case 82:
                return Category.RAIN;
            case 71:
            case 73:
            case 75:
            case 77:
            case 85:
            case 86:
                return Category.SNOW;
            case 95:
            case 96:
            case 99:
                return Category.THUNDER;
            default:
                return Category.UNKNOWN;
        }
    }

    /** 风向角度 → 八方位中文；负数或超 360 的值先规范化再计算。 */
    public static String windDirText(int degree) {
        String[] dirs = {"北", "东北", "东", "东南", "南", "西南", "西", "西北"};
        int normalized = ((degree % 360) + 360) % 360;
        return dirs[(int) ((normalized + 22.5) / 45) % 8];
    }
}
