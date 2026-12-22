package com.wujiawei.weather;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.wujiawei.weather.data.remote.WeatherParser;
import com.wujiawei.weather.model.City;
import com.wujiawei.weather.model.CurrentWeather;
import com.wujiawei.weather.model.DailyItem;
import com.wujiawei.weather.model.HourlyItem;
import com.wujiawei.weather.model.WeatherBundle;

import org.json.JSONException;
import org.junit.Test;

import java.util.List;

/**
 * 解析层单测：用一份结构与 Open-Meteo 真实响应一致的样本 JSON 验证
 * 字段映射、逐时截取窗口、边界（缺字段/空 results）。
 * 样本手工构造，时间用 15:30 的非整点，专门覆盖小时前缀匹配逻辑。
 */
public class WeatherParserTest {

    /** 与真实接口字段结构一致的最小样本（长沙坐标，当前时间 15:30）。 */
    private static final String FORECAST_JSON =
            "{\"latitude\":28.19,\"longitude\":112.98,\"timezone\":\"Asia/Shanghai\","
            + "\"current\":{\"time\":\"2026-12-22T15:30\",\"temperature_2m\":9.6,"
            + "\"relative_humidity_2m\":56,\"apparent_temperature\":7.1,\"is_day\":1,"
            + "\"precipitation\":0.0,\"weather_code\":3,\"wind_speed_10m\":8.2,"
            + "\"wind_direction_10m\":315,\"surface_pressure\":1018.2},"
            + "\"hourly\":{\"time\":[\"2026-12-22T13:00\",\"2026-12-22T14:00\","
            + "\"2026-12-22T15:00\",\"2026-12-22T16:00\",\"2026-12-22T17:00\","
            + "\"2026-12-22T18:00\",\"2026-12-22T19:00\",\"2026-12-22T20:00\","
            + "\"2026-12-22T21:00\",\"2026-12-22T22:00\",\"2026-12-22T23:00\","
            + "\"2026-12-23T00:00\",\"2026-12-23T01:00\",\"2026-12-23T02:00\","
            + "\"2026-12-23T03:00\",\"2026-12-23T04:00\",\"2026-12-23T05:00\","
            + "\"2026-12-23T06:00\",\"2026-12-23T07:00\",\"2026-12-23T08:00\","
            + "\"2026-12-23T09:00\",\"2026-12-23T10:00\",\"2026-12-23T11:00\","
            + "\"2026-12-23T12:00\",\"2026-12-23T13:00\",\"2026-12-23T14:00\","
            + "\"2026-12-23T15:00\",\"2026-12-23T16:00\"],"
            + "\"temperature_2m\":[11.2,10.8,10.4,9.9,9.5,8.8,7.9,7.2,6.8,6.1,5.6,5.2,"
            + "5.0,4.8,4.9,5.3,6.0,6.6,7.1,7.6,8.0,8.4,8.9,9.2,9.8,10.3,10.9,11.4],"
            + "\"weather_code\":[3,3,3,3,3,61,61,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3],"
            + "\"precipitation_probability\":[10,10,15,15,20,60,60,30,20,10,10,10,10,10,10,"
            + "10,10,10,10,10,10,10,10,10,10,10,10,10]},"
            + "\"daily\":{\"time\":[\"2026-12-22\",\"2026-12-23\"],"
            + "\"weather_code\":[3,61],\"temperature_2m_max\":[11.2,12.1],"
            + "\"temperature_2m_min\":[4.8,4.6],"
            + "\"sunrise\":[\"2026-12-22T07:10\",\"2026-12-23T07:11\"],"
            + "\"sunset\":[\"2026-12-22T17:36\",\"2026-12-23T17:36\"]}}";

    private static final String CITIES_JSON =
            "{\"results\":[{"
            + "\"id\":1815577,\"name\":\"长沙市\",\"admin1\":\"湖南\",\"admin2\":\"长沙市\","
            + "\"country\":\"中国\",\"country_code\":\"CN\","
            + "\"latitude\":28.19874,\"longitude\":112.97087,\"population\":3093980},"
            + "{\"id\":1913096,\"name\":\"长沙\",\"admin1\":\"广东\",\"admin2\":\"江门市\","
            + "\"country\":\"中国\",\"country_code\":\"CN\","
            + "\"latitude\":22.38111,\"longitude\":113.11466,\"population\":1500},"
            + "{\"id\":1819954,\"name\":\"长沙\",\"admin1\":\"離島區\",\"admin2\":\"\","
            + "\"country\":\"\",\"country_code\":\"HK\","
            + "\"latitude\":22.23572,\"longitude\":113.95342}],"
            + "\"generationtime_ms\":1.2}";

    @Test
    public void parseForecast_mapsCurrentFields() throws JSONException {
        WeatherBundle bundle = WeatherParser.parseForecast(FORECAST_JSON);
        CurrentWeather now = bundle.getCurrent();

        assertEquals("2026-12-22T15:30", now.getTime());
        assertEquals(9.6, now.getTemperature(), 0.001);
        assertEquals(7.1, now.getApparentTemp(), 0.001);
        assertEquals(56, now.getHumidity());
        assertEquals(3, now.getWeatherCode());
        assertEquals(8.2, now.getWindSpeed(), 0.001);
        assertEquals(315, now.getWindDirection());
        assertEquals("西北", now.getWindDirText());
        assertEquals(1018.2, now.getPressure(), 0.001);
        assertTrue(now.isDay());
        assertEquals("Asia/Shanghai", bundle.getTimezone());
    }

    @Test
    public void parseForecast_hourlyStartsAtCurrentHour_takesAtMost24() throws JSONException {
        WeatherBundle bundle = WeatherParser.parseForecast(FORECAST_JSON);
        List<HourlyItem> hourly = bundle.getHourly();

        // 样本给了 28 条（13:00 起到次日 16:00），当前时刻 15:30 → 从 15:00 起截 24 条
        assertEquals(24, hourly.size());
        assertEquals("2026-12-22T15:00", hourly.get(0).getTime());
        assertEquals(10.4, hourly.get(0).getTemperature(), 0.001);
        // get(3) 即 18:00，降水概率 60
        assertEquals(60, hourly.get(3).getPrecipProb());
        // 最后一条应是次日 14:00
        assertEquals("2026-12-23T14:00", hourly.get(23).getTime());
    }

    @Test
    public void parseForecast_dailyItems() throws JSONException {
        WeatherBundle bundle = WeatherParser.parseForecast(FORECAST_JSON);
        List<DailyItem> daily = bundle.getDaily();

        assertEquals(2, daily.size());
        assertEquals("2026-12-22", daily.get(0).getDate());
        assertEquals(11.2, daily.get(0).getTempMax(), 0.001);
        assertEquals(4.8, daily.get(0).getTempMin(), 0.001);
        assertEquals("2026-12-22T07:10", daily.get(0).getSunrise());
        assertEquals(61, daily.get(1).getWeatherCode());
    }

    @Test
    public void parseCities_mapsAllFields() throws JSONException {
        List<City> cities = WeatherParser.parseCities(CITIES_JSON);

        assertEquals(3, cities.size());

        // 第一条：大城市主记录，含 id / 人口 / 区县
        assertEquals(1815577L, cities.get(0).getGeoId());
        assertEquals("长沙市", cities.get(0).getName());
        assertEquals("湖南", cities.get(0).getAdmin1());
        assertEquals("长沙市", cities.get(0).getAdmin2());
        assertEquals(3093980L, cities.get(0).getPopulation());
        assertEquals(28.19874, cities.get(0).getLatitude(), 0.001);
        // 副标题：区县与城市同名时省略，避免"长沙 · 长沙市"
        assertEquals("湖南 · 长沙市 · 中国", cities.get(0).getSubtitle());

        // 第二条：同名小镇，靠区县消歧
        assertEquals("广东 · 江门市 · 中国", cities.get(1).getSubtitle());

        // 第三条：中国香港条目，GeoNames 缺 country 字段，须按代码补规范标注
        assertEquals("離島區", cities.get(2).getAdmin1());
        assertEquals("中国香港", cities.get(2).getCountryDisplay());
        assertEquals("離島區 · 中国香港", cities.get(2).getSubtitle());
    }

    @Test
    public void parseCities_emptyOrMissingResults_returnsEmptyList() throws JSONException {
        // 无匹配时 Open-Meteo 返回不带 results 字段的 JSON
        assertEquals(0, WeatherParser.parseCities("{\"generationtime_ms\":0.5}").size());
        assertEquals(0, WeatherParser.parseCities("{\"results\":[]}").size());
    }

    @Test
    public void parseForecast_missingOptionalFields_neverCrashes() throws JSONException {
        // 与 FORECAST_JSON 同构的最小样本：不含 precipitation_probability 与 sunrise/sunset
        String stripped =
                "{\"latitude\":28.19,\"longitude\":112.98,\"timezone\":\"Asia/Shanghai\","
                + "\"current\":{\"time\":\"2026-12-22T15:30\",\"temperature_2m\":9.6,"
                + "\"relative_humidity_2m\":56,\"apparent_temperature\":7.1,\"is_day\":1,"
                + "\"precipitation\":0.0,\"weather_code\":3,\"wind_speed_10m\":8.2,"
                + "\"wind_direction_10m\":315,\"surface_pressure\":1018.2},"
                + "\"hourly\":{\"time\":[\"2026-12-22T15:00\",\"2026-12-22T16:00\","
                + "\"2026-12-22T17:00\",\"2026-12-22T18:00\",\"2026-12-22T19:00\","
                + "\"2026-12-22T20:00\",\"2026-12-22T21:00\",\"2026-12-22T22:00\","
                + "\"2026-12-22T23:00\",\"2026-12-23T00:00\",\"2026-12-23T01:00\","
                + "\"2026-12-23T02:00\",\"2026-12-23T03:00\",\"2026-12-23T04:00\","
                + "\"2026-12-23T05:00\",\"2026-12-23T06:00\",\"2026-12-23T07:00\","
                + "\"2026-12-23T08:00\",\"2026-12-23T09:00\",\"2026-12-23T10:00\","
                + "\"2026-12-23T11:00\",\"2026-12-23T12:00\",\"2026-12-23T13:00\","
                + "\"2026-12-23T14:00\"],"
                + "\"temperature_2m\":[10.4,9.9,9.5,8.8,7.9,7.2,6.8,6.1,5.6,5.2,"
                + "5.0,4.8,4.9,5.3,6.0,6.6,7.1,7.6,8.0,8.4,8.9,9.2,9.8,10.3],"
                + "\"weather_code\":[3,3,3,61,61,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3]},"
                + "\"daily\":{\"time\":[\"2026-12-22\"],"
                + "\"weather_code\":[3],\"temperature_2m_max\":[11.2],"
                + "\"temperature_2m_min\":[4.8]}}";
        WeatherBundle bundle = WeatherParser.parseForecast(stripped);
        assertEquals(24, bundle.getHourly().size());
        assertEquals(0, bundle.getHourly().get(0).getPrecipProb());
        assertEquals("", bundle.getDaily().get(0).getSunrise());
    }
}
