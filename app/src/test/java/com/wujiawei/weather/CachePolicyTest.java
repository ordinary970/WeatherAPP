package com.wujiawei.weather;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.wujiawei.weather.util.CachePolicy;

import org.junit.Test;

/** 缓存新鲜度策略：边界值全覆盖。 */
public class CachePolicyTest {

    private static final long NOW = 1_700_000_000_000L;

    @Test
    public void fresh_within30Minutes() {
        assertTrue(CachePolicy.isFresh(NOW - CachePolicy.FRESH_WINDOW_MILLIS, NOW));  // 恰好 30 分钟，仍在窗口内
        assertTrue(CachePolicy.isFresh(NOW - 60_000, NOW));                            // 1 分钟前
        assertTrue(CachePolicy.isFresh(NOW, NOW));                                      // 刚抓的
    }

    @Test
    public void stale_beyond30Minutes() {
        assertFalse(CachePolicy.isFresh(NOW - CachePolicy.FRESH_WINDOW_MILLIS - 1, NOW)); // 30 分钟零 1 秒
        assertFalse(CachePolicy.isFresh(NOW - 24 * 60 * 60 * 1000L, NOW));               // 一天前
    }

    @Test
    public void futureTimestamp_treatedAsFresh() {
        // 系统时间回拨场景：fetchedAt 在未来，不应被误判为过期
        assertTrue(CachePolicy.isFresh(NOW + 60_000, NOW));
    }
}
