package com.wujiawei.weather;

import static org.junit.Assert.assertEquals;

import com.wujiawei.weather.util.WmoCodeMapper.Category;

import org.junit.Test;

/** WMO 映射表逐码段抽查：每个分类至少覆盖一个边界码。 */
public class WmoCodeMapperTest {

    @Test
    public void desc_returnsChinese_forEverySegment() {
        assertEquals("晴", com.wujiawei.weather.util.WmoCodeMapper.desc(0));
        assertEquals("多云", com.wujiawei.weather.util.WmoCodeMapper.desc(2));
        assertEquals("阴", com.wujiawei.weather.util.WmoCodeMapper.desc(3));
        assertEquals("有雾", com.wujiawei.weather.util.WmoCodeMapper.desc(45));
        assertEquals("毛毛雨", com.wujiawei.weather.util.WmoCodeMapper.desc(53));
        assertEquals("小雨", com.wujiawei.weather.util.WmoCodeMapper.desc(61));
        assertEquals("大雪", com.wujiawei.weather.util.WmoCodeMapper.desc(75));
        assertEquals("强阵雨", com.wujiawei.weather.util.WmoCodeMapper.desc(82));
        assertEquals("雷阵雨", com.wujiawei.weather.util.WmoCodeMapper.desc(95));
        assertEquals("强雷阵雨伴冰雹", com.wujiawei.weather.util.WmoCodeMapper.desc(99));
    }

    @Test
    public void desc_unknownCode_neverCrashes() {
        // 接口未来新增码位时界面不能崩，必须回落到占位文案
        assertEquals("未知天气", com.wujiawei.weather.util.WmoCodeMapper.desc(42));
        assertEquals("未知天气", com.wujiawei.weather.util.WmoCodeMapper.desc(-1));
    }

    @Test
    public void category_coversAllSegments() {
        assertEquals(Category.CLEAR, com.wujiawei.weather.util.WmoCodeMapper.category(0));
        assertEquals(Category.PARTLY_CLOUDY, com.wujiawei.weather.util.WmoCodeMapper.category(2));
        assertEquals(Category.CLOUDY, com.wujiawei.weather.util.WmoCodeMapper.category(3));
        assertEquals(Category.FOG, com.wujiawei.weather.util.WmoCodeMapper.category(48));
        assertEquals(Category.DRIZZLE, com.wujiawei.weather.util.WmoCodeMapper.category(57));
        assertEquals(Category.RAIN, com.wujiawei.weather.util.WmoCodeMapper.category(65));
        assertEquals(Category.SNOW, com.wujiawei.weather.util.WmoCodeMapper.category(85));
        assertEquals(Category.THUNDER, com.wujiawei.weather.util.WmoCodeMapper.category(99));
        assertEquals(Category.UNKNOWN, com.wujiawei.weather.util.WmoCodeMapper.category(42));
    }

    @Test
    public void windDirText_mapsEightPoints() {
        assertEquals("北", com.wujiawei.weather.util.WmoCodeMapper.windDirText(0));
        assertEquals("东北", com.wujiawei.weather.util.WmoCodeMapper.windDirText(45));
        assertEquals("西北", com.wujiawei.weather.util.WmoCodeMapper.windDirText(310));
        assertEquals("北", com.wujiawei.weather.util.WmoCodeMapper.windDirText(360));
        assertEquals("北", com.wujiawei.weather.util.WmoCodeMapper.windDirText(-10));
    }
}
