package com.wujiawei.weather.data.db;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * 城市表：多城市管理的持久层（M4 搜索页写入，M3 先承载预置城市）。
 * selected 标记保证"当前城市"全局唯一——它是首页天气的查询键。
 */
@Entity(tableName = "city")
public class CityEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "name")
    public String name;          // 城市名，如"长沙"

    @ColumnInfo(name = "admin1")
    public String admin1;        // 一级行政区，同名消歧用

    /** 二级行政区（区/县），v2 新增：搜索候选消歧"广东 · 汕尾市"。 */
    @ColumnInfo(name = "admin2")
    public String admin2 = "";

    @ColumnInfo(name = "country")
    public String country;

    @ColumnInfo(name = "latitude")
    public double latitude;

    @ColumnInfo(name = "longitude")
    public double longitude;

    @ColumnInfo(name = "sort_order")
    public int sortOrder;       // 城市列表排序

    @ColumnInfo(name = "selected")
    public boolean selected;    // 是否当前选中城市
}
