package com.wujiawei.weather.data.remote;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Open-Meteo 接口 URL 构造器。两个接口均免 key：
 * forecast 一次请求取回实时 + 逐时 + 每日三段；geocoding 做中文城市名搜索。
 * 参数冻结于方案定稿 v3，改动需同步 WeatherParser 与单测。
 */
public final class WeatherApi {

    private static final String FORECAST_BASE = "https://api.open-meteo.com/v1/forecast";
    private static final String GEO_BASE = "https://geocoding-api.open-meteo.com/v1/search";

    private WeatherApi() { }

    /** 天气请求：current 七项 + 逐时三项 + 每日五项，时区自动对齐，取 7 天。 */
    public static String forecastUrl(double latitude, double longitude) {
        return FORECAST_BASE
                + "?latitude=" + latitude
                + "&longitude=" + longitude
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,"
                + "is_day,precipitation,weather_code,wind_speed_10m,wind_direction_10m,surface_pressure"
                + "&hourly=temperature_2m,weather_code,precipitation_probability"
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset"
                + "&timezone=auto"
                + "&forecast_days=7";
    }

    /** 城市搜索：中文关键词 + 中文返回 + 最多 10 条（同名城市靠 admin1 消歧）。 */
    public static String geocodingUrl(String query) {
        // 查询词必须 URL 编码，否则中文会破坏请求行
        String encoded = URLEncoder.encode(query, StandardCharsets.UTF_8);
        return GEO_BASE + "?name=" + encoded + "&count=10&language=zh&format=json";
    }
}
