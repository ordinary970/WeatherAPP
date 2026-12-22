package com.wujiawei.weather.data.remote;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * OkHttp 薄封装：全应用共用一个带超时的 Client 实例（连接池/线程池复用）。
 * 设计取舍：同步 get() 供 Repository 在子线程调用（调用方负责切线程），
 * 异步 getAsync() 供简单场景直接用；两类入口最终走同一个 Client。
 */
public final class HttpUtil {

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)   // 建连超时：弱网快速失败
            .readTimeout(15, TimeUnit.SECONDS)      // 读超时：响应慢于 15s 放弃
            .retryOnConnectionFailure(true)         // 连接失败自动重试一次
            .build();

    private HttpUtil() { }

    /** 同步 GET：返回响应体字符串；非 2xx 或网络异常抛 IOException。调用方须在子线程调用。 */
    public static String get(String url) throws IOException {
        Request request = new Request.Builder().url(url).build();
        try (Response response = CLIENT.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                // 把 HTTP 状态码带进异常信息，便于上层区分 4xx/5xx
                throw new IOException("HTTP " + response.code());
            }
            ResponseBody body = response.body();
            return body == null ? "" : body.string();
        }
    }

    /** 异步 GET 回调：onSuccess/onFailure 都在 OkHttp 子线程回调，更新 UI 前须自行切主线程。 */
    public interface Callback {
        void onSuccess(String body);
        void onFailure(Exception e);
    }

    public static void getAsync(String url, Callback callback) {
        Request request = new Request.Builder().url(url).build();
        CLIENT.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                callback.onFailure(e);
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                try (response) {
                    if (!response.isSuccessful()) {
                        callback.onFailure(new IOException("HTTP " + response.code()));
                        return;
                    }
                    ResponseBody body = response.body();
                    callback.onSuccess(body == null ? "" : body.string());
                }
            }
        });
    }
}
