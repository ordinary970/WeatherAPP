package com.wujiawei.weather.model;

/** 每日预报条目：7 天列表。 */
public class DailyItem {

    private final String date;    // "2026-12-22"
    private final int weatherCode;
    private final double tempMax;
    private final double tempMin;
    private final String sunrise; // "2026-12-22T07:19"
    private final String sunset;

    public DailyItem(String date, int weatherCode, double tempMax, double tempMin,
                     String sunrise, String sunset) {
        this.date = date;
        this.weatherCode = weatherCode;
        this.tempMax = tempMax;
        this.tempMin = tempMin;
        this.sunrise = sunrise;
        this.sunset = sunset;
    }

    public String getDate() { return date; }
    public int getWeatherCode() { return weatherCode; }
    public double getTempMax() { return tempMax; }
    public double getTempMin() { return tempMin; }
    public String getSunrise() { return sunrise; }
    public String getSunset() { return sunset; }

    /** 列表展示用短日期："12-22"。 */
    public String getShortDate() {
        return date.substring(5);
    }
}
