package com.wujiawei.weather;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.wujiawei.weather.util.CityMatcher;

import org.junit.Test;

/** 城市归一化查重：解决"长沙市/湖南"与"长沙/湖南省"判定同城的问题。 */
public class CityMatcherTest {

    @Test
    public void normalizeName_stripsTrailingShi() {
        assertEquals("长沙", CityMatcher.normalizeName("长沙市"));
        assertEquals("深圳", CityMatcher.normalizeName("深圳"));
        assertEquals("", CityMatcher.normalizeName(null));
        // "沙市"这类两个字以市结尾的专名不应被误裁
        assertEquals("沙市", CityMatcher.normalizeName("沙市"));
    }

    @Test
    public void normalizeAdmin_stripsSuffix() {
        assertEquals("湖南", CityMatcher.normalizeAdmin("湖南省"));
        assertEquals("重庆", CityMatcher.normalizeAdmin("重庆市"));
        assertEquals("广西壮族自治区", CityMatcher.normalizeAdmin("广西壮族自治区"));
    }

    @Test
    public void sameCity_matchesDifferentSpelling() {
        // 预置库写法 vs 接口返回写法，应判定同城
        assertTrue(CityMatcher.sameCity("长沙市", "湖南", "长沙", "湖南省"));
        assertTrue(CityMatcher.sameCity("深圳", "广东省", "深圳市", "广东"));
        // 不同城市不误判
        assertFalse(CityMatcher.sameCity("长沙市", "湖南", "长沙", "广东"));
        assertFalse(CityMatcher.sameCity("长沙", "广东", "长沙县", "湖南"));
    }
}
