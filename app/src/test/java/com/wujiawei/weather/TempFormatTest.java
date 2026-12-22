package com.wujiawei.weather;

import static org.junit.Assert.assertEquals;

import com.wujiawei.weather.util.TempFormat;

import org.junit.Test;

/** 摄氏/华氏换算：含两种刻度的交点 -40°。 */
public class TempFormatTest {

    @Test
    public void toFahrenheit_coversKeyPoints() {
        assertEquals(32.0, TempFormat.toFahrenheit(0), 0.001);
        assertEquals(212.0, TempFormat.toFahrenheit(100), 0.001);
        assertEquals(-40.0, TempFormat.toFahrenheit(-40), 0.001);   // 两刻度唯一交点
        assertEquals(89.6, TempFormat.toFahrenheit(32), 0.001);
    }

    @Test
    public void toFahrenheit_negativeWinterTemp() {
        assertEquals(14.0, TempFormat.toFahrenheit(-10), 0.001);
    }
}
