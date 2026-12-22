package com.wujiawei.weather.data.repository;

import com.wujiawei.weather.data.remote.HttpUtil;
import com.wujiawei.weather.data.remote.WeatherApi;
import com.wujiawei.weather.data.remote.WeatherParser;
import com.wujiawei.weather.model.WeatherBundle;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 天气数据的唯一入口（Repository 模式）。
 * M2 为纯网络版：固定 2 线程池里同步请求，回调切回调用方线程池。
 * M3 将升级为单一数据源：Room 缓存优先 + 30 分钟新鲜度 + 失败回退，
 * 届时 loadWeather 的对外签名保持不变，UI 层零改动。
 */
public class WeatherRepository {

    private static volatile WeatherRepository instance;

    public static WeatherRepository getInstance() {
        if (instance == null) {                 // 双重检查锁：全应用单例
            synchronized (WeatherRepository.class) {
                if (instance == null) {
                    instance = new WeatherRepository();
                }
            }
        }
        return instance;
    }

    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    private WeatherRepository() { }

    /** 数据回调：onSuccess/onError 均在工作线程触发，ViewModel 用 postValue 切线程。 */
    public interface LoadCallback {
        void onSuccess(WeatherBundle bundle);
        void onError(String message);
    }

    /**
     * 加载某城市天气。
     * @param forceRefresh M2 版本该参数仅保留签名；M3 起为 true 时绕过缓存新鲜度强制拉新。
     */
    public void loadWeather(String cityName, double latitude, double longitude,
                            boolean forceRefresh, LoadCallback callback) {
        executor.execute(() -> {
            try {
                String json = HttpUtil.get(WeatherApi.forecastUrl(latitude, longitude));
                callback.onSuccess(WeatherParser.parseForecast(json));
            } catch (Exception e) {
                // 网络超时 / HTTP 状态码 / JSON 解析异常统一归口为可读消息
                callback.onError(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        });
    }
}
