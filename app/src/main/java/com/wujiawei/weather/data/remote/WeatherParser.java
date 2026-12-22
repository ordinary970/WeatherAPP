package com.wujiawei.weather.data.remote;

import com.wujiawei.weather.model.City;
import com.wujiawei.weather.model.CurrentWeather;
import com.wujiawei.weather.model.DailyItem;
import com.wujiawei.weather.model.HourlyItem;
import com.wujiawei.weather.model.WeatherBundle;
import com.wujiawei.weather.util.WmoCodeMapper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Open-Meteo 响应 → 模型对象。手写 org.json 解析（定稿选型：不引 Gson）。
 * 两个入口：parseForecast（天气主接口）、parseCities（城市搜索）。
 * 缺字段一律用 opt 系列 API 兜底，解析层自身不向外抛细节字段异常。
 */
public final class WeatherParser {

    private WeatherParser() { }

    /** 解析天气主接口响应。逐时数据从当前小时开始截取 24 条。 */
    public static WeatherBundle parseForecast(String json) throws JSONException {
        JSONObject root = new JSONObject(json);

        JSONObject current = root.getJSONObject("current");
        int code = current.optInt("weather_code", -1);
        CurrentWeather now = new CurrentWeather(
                current.optString("time"),
                current.optDouble("temperature_2m", 0),
                current.optDouble("apparent_temperature", 0),
                current.optInt("relative_humidity_2m", 0),
                current.optDouble("precipitation", 0),
                code,
                current.optDouble("wind_speed_10m", 0),
                current.optInt("wind_direction_10m", 0),
                WmoCodeMapper.windDirText(current.optInt("wind_direction_10m", 0)),
                current.optDouble("surface_pressure", 0),
                current.optInt("is_day", 1) == 1);

        List<HourlyItem> hourly = parseHourly(root.getJSONObject("hourly"),
                current.optString("time"));
        List<DailyItem> daily = parseDaily(root.getJSONObject("daily"));

        return new WeatherBundle(now, hourly, daily,
                root.optString("timezone"), System.currentTimeMillis());
    }

    /**
     * 逐时段解析：以当前观测时间的小时为起点向后截取 24 条。
     * current.time 精度可能是 15 分钟（如 ...T15:30），所以按小时前缀匹配起点。
     */
    private static List<HourlyItem> parseHourly(JSONObject hourly, String currentTime) {
        JSONArray times = hourly.optJSONArray("time");
        JSONArray temps = hourly.optJSONArray("temperature_2m");
        JSONArray codes = hourly.optJSONArray("weather_code");
        JSONArray probs = hourly.optJSONArray("precipitation_probability");
        List<HourlyItem> result = new ArrayList<>();
        if (times == null || temps == null || codes == null) {
            return result;
        }
        String hourPrefix = currentTime.length() >= 13
                ? currentTime.substring(0, 13) : currentTime;   // "2026-12-22T15"
        int start = 0;
        for (int i = 0; i < times.length(); i++) {
            if (times.optString(i).startsWith(hourPrefix)) {
                start = i;
                break;
            }
        }
        int end = Math.min(start + 24, times.length());
        for (int i = start; i < end; i++) {
            result.add(new HourlyItem(
                    times.optString(i),
                    temps.optDouble(i, 0),
                    codes.optInt(i, -1),
                    probs == null ? 0 : probs.optInt(i, 0)));
        }
        return result;
    }

    /** 每日段解析：forecast_days=7 对应 7 条。 */
    private static List<DailyItem> parseDaily(JSONObject daily) {
        JSONArray dates = daily.optJSONArray("time");
        JSONArray codes = daily.optJSONArray("weather_code");
        JSONArray maxes = daily.optJSONArray("temperature_2m_max");
        JSONArray mins = daily.optJSONArray("temperature_2m_min");
        JSONArray sunrises = daily.optJSONArray("sunrise");
        JSONArray sunsets = daily.optJSONArray("sunset");
        List<DailyItem> result = new ArrayList<>();
        if (dates == null || codes == null || maxes == null || mins == null) {
            return result;
        }
        for (int i = 0; i < dates.length(); i++) {
            result.add(new DailyItem(
                    dates.optString(i),
                    codes.optInt(i, -1),
                    maxes.optDouble(i, 0),
                    mins.optDouble(i, 0),
                    sunrises == null ? "" : sunrises.optString(i),
                    sunsets == null ? "" : sunsets.optString(i)));
        }
        return result;
    }

    /** 解析城市搜索结果；无 results 字段（无匹配）返回空列表。 */
    public static List<City> parseCities(String json) throws JSONException {
        List<City> result = new ArrayList<>();
        JSONObject root = new JSONObject(json);
        JSONArray results = root.optJSONArray("results");
        if (results == null) {
            return result;
        }
        for (int i = 0; i < results.length(); i++) {
            JSONObject item = results.getJSONObject(i);
            result.add(new City(
                    item.optLong("id", 0),
                    item.optString("name"),
                    item.optString("admin1"),
                    item.optString("admin2"),
                    item.optString("country"),
                    item.optString("country_code"),
                    item.optDouble("latitude", 0),
                    item.optDouble("longitude", 0),
                    item.optLong("population", 0)));
        }
        return result;
    }
}
