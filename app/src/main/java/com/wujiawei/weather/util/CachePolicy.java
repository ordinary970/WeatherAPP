package com.wujiawei.weather.util;

/**
 * 缓存新鲜度策略：定稿为"30 分钟内的缓存视为新鲜，直接命中不再发请求"。
 * 抽成纯函数是为了让这一核心策略可以被 JVM 单测直接覆盖。
 */
public final class CachePolicy {

    /** 新鲜窗口：30 分钟。 */
    public static final long FRESH_WINDOW_MILLIS = 30L * 60 * 1000;

    private CachePolicy() { }

    /** fetchedAt 距 now 是否还在新鲜窗口内。 */
    public static boolean isFresh(long fetchedAt, long now) {
        return now - fetchedAt <= FRESH_WINDOW_MILLIS;
    }
}
