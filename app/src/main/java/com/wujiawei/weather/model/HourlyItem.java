package com.wujiawei.weather.model;

/** 逐时预报条目：24 小时横向列表与温度折线共用同一数据源。 */
public class HourlyItem {

    private final String time;         // "2026-12-22T15:00"
    private final double temperature;  // ℃
    private final int weatherCode;     // WMO 码
    private final int precipProb;      // 降水概率 %

    public HourlyItem(String time, double temperature, int weatherCode, int precipProb) {
        this.time = time;
        this.temperature = temperature;
        this.weatherCode = weatherCode;
        this.precipProb = precipProb;
    }

    public String getTime() { return time; }
    public double getTemperature() { return temperature; }
    public int getWeatherCode() { return weatherCode; }
    public int getPrecipProb() { return precipProb; }

    /** 列表展示用短时间："15时"。 */
    public String getShortTime() {
        // time 形如 2026-12-22T15:00，第 11-12 位即小时
        return time.substring(11, 13) + "时";
    }
}
