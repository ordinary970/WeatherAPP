package com.wujiawei.weather.ui.main;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.wujiawei.weather.model.WeatherBundle;

/**
 * 首页 UI 状态：加载中 / 成功 / 失败 三态 + 数据来源。
 * 来源决定状态条的显示文案（"更新于 / 缓存 / 离线"），UI 只认标记不做判断。
 */
public class UiState {

    public enum Status { LOADING, SUCCESS, ERROR }

    /** 数据从哪来：网络直取 / 新鲜缓存命中 / 网络失败回退到过期缓存。 */
    public enum Source { NETWORK, CACHE_FRESH, STALE_OFFLINE }

    private final Status status;
    private final WeatherBundle data;
    private final String message;
    private final Source source;

    private UiState(Status status, WeatherBundle data, String message, Source source) {
        this.status = status;
        this.data = data;
        this.message = message;
        this.source = source;
    }

    public static UiState loading() {
        return new UiState(Status.LOADING, null, null, null);
    }

    public static UiState success(WeatherBundle bundle, @NonNull Source source) {
        return new UiState(Status.SUCCESS, bundle, null, source);
    }

    public static UiState error(String message) {
        return new UiState(Status.ERROR, null, message, null);
    }

    @NonNull
    public Status getStatus() { return status; }

    @Nullable
    public WeatherBundle getData() { return data; }

    public String getMessage() { return message == null ? "" : message; }

    @NonNull
    public Source getSource() { return source == null ? Source.NETWORK : source; }
}
