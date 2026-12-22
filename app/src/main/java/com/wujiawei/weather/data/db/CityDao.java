package com.wujiawei.weather.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/** 城市表 DAO。 */
@Dao
public interface CityDao {

    @Insert
    long insert(CityEntity city);

    @Update
    void update(CityEntity city);

    @Query("SELECT * FROM city ORDER BY sort_order, id")
    List<CityEntity> getAll();

    @Query("SELECT * FROM city WHERE selected = 1 LIMIT 1")
    CityEntity getSelected();

    /** 单条 SQL 把选中标记归位到目标城市：所有行 SET selected = (本行 id 是否等于 :id)。 */
    @Query("UPDATE city SET selected = (id = :id)")
    void setSelected(long id);

    @Query("SELECT COUNT(*) FROM city")
    int count();

    @Query("DELETE FROM city WHERE id = :id")
    void delete(long id);
}
