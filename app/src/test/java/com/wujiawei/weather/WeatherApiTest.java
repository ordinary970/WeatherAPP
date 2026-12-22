package com.wujiawei.weather;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.wujiawei.weather.data.remote.WeatherApi;

import org.junit.Test;

/** URL 构造器：参数齐全性 + 中文编码。 */
public class WeatherApiTest {

    @Test
    public void forecastUrl_containsCoordinatesAndRanges() {
        String url = WeatherApi.forecastUrl(28.19, 112.98);
        assertTrue(url, url.startsWith("https://api.open-meteo.com/v1/forecast?"));
        assertTrue(url, url.contains("latitude=28.19"));
        assertTrue(url, url.contains("longitude=112.98"));
        assertTrue(url, url.contains("timezone=auto"));
        assertTrue(url, url.contains("forecast_days=7"));
        assertTrue(url, url.contains("current=temperature_2m"));
        assertTrue(url, url.contains("hourly=temperature_2m,weather_code,precipitation_probability"));
        assertTrue(url, url.contains("daily=weather_code,temperature_2m_max"));
    }

    @Test
    public void geocodingUrl_encodesChineseQuery() {
        String url = WeatherApi.geocodingUrl("长沙");
        assertTrue(url, url.startsWith("https://geocoding-api.open-meteo.com/v1/search?"));
        // "长沙" 的 UTF-8 URL 编码
        assertTrue(url, url.contains("name=%E9%95%BF%E6%B2%99"));
        assertTrue(url, url.contains("count=10"));
        assertTrue(url, url.contains("language=zh"));
    }
}
