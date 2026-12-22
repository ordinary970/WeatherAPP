package com.wujiawei.weather.model;

import java.util.Collections;
import java.util.List;

/** 一次完整天气结果的聚合体：实时 + 逐时 + 每日，也是 Room 缓存的还原目标。 */
public class WeatherBundle {

    private final CurrentWeather current;
    private final List<HourlyItem> hourly;
    private final List<DailyItem> daily;
    private final String timezone;
    private final long fetchedAt;   // 抓取时间戳，缓存新鲜度判断依据

    public WeatherBundle(CurrentWeather current, List<HourlyItem> hourly,
                         List<DailyItem> daily, String timezone, long fetchedAt) {
        this.current = current;
        this.hourly = hourly == null ? Collections.emptyList() : hourly;
        this.daily = daily == null ? Collections.emptyList() : daily;
        this.timezone = timezone;
        this.fetchedAt = fetchedAt;
    }

    public CurrentWeather getCurrent() { return current; }
    public List<HourlyItem> getHourly() { return hourly; }
    public List<DailyItem> getDaily() { return daily; }
    public String getTimezone() { return timezone; }
    public long getFetchedAt() { return fetchedAt; }
}
