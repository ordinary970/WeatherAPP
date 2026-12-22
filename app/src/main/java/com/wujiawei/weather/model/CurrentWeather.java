package com.wujiawei.weather.model;

/** 实时天气：来自 Forecast 接口的 current 段。 */
public class CurrentWeather {

    private final String time;           // 观测时间，如 "2026-12-22T15:30"
    private final double temperature;    // 气温 ℃
    private final double apparentTemp;   // 体感温度 ℃
    private final int humidity;          // 相对湿度 %
    private final double precipitation;  // 当前降水量 mm
    private final int weatherCode;       // WMO 天气码 0-99
    private final double windSpeed;      // 风速 km/h
    private final int windDirection;     // 风向角度 0-359
    private final String windDirText;    // 八方位中文，如"西北"
    private final double pressure;       // 地表气压 hPa
    private final boolean isDay;         // 是否白天（决定图标与背景昼夜态）

    public CurrentWeather(String time, double temperature, double apparentTemp, int humidity,
                          double precipitation, int weatherCode, double windSpeed,
                          int windDirection, String windDirText, double pressure, boolean isDay) {
        this.time = time;
        this.temperature = temperature;
        this.apparentTemp = apparentTemp;
        this.humidity = humidity;
        this.precipitation = precipitation;
        this.weatherCode = weatherCode;
        this.windSpeed = windSpeed;
        this.windDirection = windDirection;
        this.windDirText = windDirText;
        this.pressure = pressure;
        this.isDay = isDay;
    }

    public String getTime() { return time; }
    public double getTemperature() { return temperature; }
    public double getApparentTemp() { return apparentTemp; }
    public int getHumidity() { return humidity; }
    public double getPrecipitation() { return precipitation; }
    public int getWeatherCode() { return weatherCode; }
    public double getWindSpeed() { return windSpeed; }
    public int getWindDirection() { return windDirection; }
    public String getWindDirText() { return windDirText; }
    public double getPressure() { return pressure; }
    public boolean isDay() { return isDay; }
}
