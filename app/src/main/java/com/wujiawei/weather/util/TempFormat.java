package com.wujiawei.weather.util;

import android.content.Context;

/**
 * 温度单位：℃/℉ 的存储、切换与格式化。
 * 持久化在 SharedPreferences；纯换算逻辑（toFahrenheit）独立成静态方法供单测覆盖。
 * 所有界面温度统一经 format() 输出，单位切换后重渲染即全量生效。
 */
public final class TempFormat {

    private static final String PREFS = "weather_prefs";
    private static final String KEY_CELSIUS = "unit_celsius";

    private TempFormat() { }

    /** 摄氏 → 华氏。注意 -40 是两种刻度的交点。 */
    public static double toFahrenheit(double celsius) {
        return celsius * 9.0 / 5.0 + 32.0;
    }

    /** 当前是否摄氏单位。默认摄氏。 */
    public static boolean isCelsius(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_CELSIUS, true);
    }

    /** 切换单位。 */
    public static void toggle(Context context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_CELSIUS, !isCelsius(context))
                .apply();
    }

    /** 按当前单位格式化温度："7°" / "45°"（四舍五入取整）。 */
    public static String format(Context context, double celsius) {
        return formatValue(context, celsius);
    }

    /** 按指定上下文的当前单位格式化（供自定义 View 等复用）。 */
    public static String formatValue(Context context, double celsius) {
        double value = isCelsius(context) ? celsius : toFahrenheit(celsius);
        return Math.round(value) + "°";
    }
}
