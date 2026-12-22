package com.wujiawei.weather.data.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Room 数据库单例：两张表，版本 1。
 * exportSchema 关闭（个人项目无跨版本迁移诉求）。
 * 所有 DAO 调用都发生在 WeatherRepository 的工作线程，不锁主线程。
 */
@Database(
        entities = {CityEntity.class, WeatherCacheEntity.class},
        version = 1,
        exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract CityDao cityDao();

    public abstract WeatherCacheDao cacheDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {                 // 双重检查锁
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "weather.db")
                            .build();
                }
            }
        }
        return instance;
    }
}
