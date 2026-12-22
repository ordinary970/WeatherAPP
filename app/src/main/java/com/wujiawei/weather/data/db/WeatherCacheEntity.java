package com.wujiawei.weather.data.db;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 天气缓存表：按城市存"接口返回的原始 JSON + 抓取时间戳"。
 * 存原文而不是解析后的对象——Schema 永不随模型演进变化，
 * 且命中缓存时完整走一遍反序列化，解析逻辑只有一条路径。
 * 城市删除时级联清掉它的缓存。
 */
@Entity(tableName = "weather_cache",
        foreignKeys = @ForeignKey(
                entity = CityEntity.class,
                parentColumns = "id",
                childColumns = "city_id",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("city_id")})
public class WeatherCacheEntity {

    @PrimaryKey
    @ColumnInfo(name = "city_id")
    public long cityId;         // 对应 city.id，一城一缓存

    @ColumnInfo(name = "raw_json")
    public String rawJson;       // Open-Meteo 原始响应

    @ColumnInfo(name = "fetched_at")
    public long fetchedAt;       // 抓取时间戳，新鲜度判断依据

    public WeatherCacheEntity(long cityId, String rawJson, long fetchedAt) {
        this.cityId = cityId;
        this.rawJson = rawJson;
        this.fetchedAt = fetchedAt;
    }
}
