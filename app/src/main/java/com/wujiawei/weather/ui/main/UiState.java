package com.wujiawei.weather.ui.main;

import androidx.annotation.NonNull;

import com.wujiawei.weather.model.WeatherBundle;

/**
 * 首页 UI 状态：加载中 / 成功 / 失败 三态。
 * LiveData 只暴露不可变 UiState，UI 层仅渲染不做业务判断（单向数据流）。
 */
public class UiState {

    public enum Status { LOADING, SUCCESS, ERROR }

    private final Status status;
    private final WeatherBundle data;   // SUCCESS 时非空
    private final String message;       // ERROR 时的可读原因

    private UiState(Status status, WeatherBundle data, String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    public static UiState loading() {
        return new UiState(Status.LOADING, null, null);
    }

    public static UiState success(WeatherBundle bundle) {
        return new UiState(Status.SUCCESS, bundle, null);
    }

    public static UiState error(String message) {
        return new UiState(Status.ERROR, null, message);
    }

    @NonNull
    public Status getStatus() { return status; }
    public WeatherBundle getData() { return data; }
    public String getMessage() { return message == null ? "" : message; }
}
