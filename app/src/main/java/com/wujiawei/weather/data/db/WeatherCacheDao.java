package com.wujiawei.weather.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

/** 天气缓存表 DAO。 */
@Dao
public interface WeatherCacheDao {

    /** 同城覆盖写入（一城一缓存）。 */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(WeatherCacheEntity cache);

    @Query("SELECT * FROM weather_cache WHERE city_id = :cityId LIMIT 1")
    WeatherCacheEntity get(long cityId);

    /** 清掉早于阈值的历史缓存，防止库无限膨胀；返回删除行数。 */
    @Query("DELETE FROM weather_cache WHERE fetched_at < :threshold")
    int pruneOlderThan(long threshold);

    @Query("DELETE FROM weather_cache WHERE city_id = :cityId")
    void deleteByCity(long cityId);
}
