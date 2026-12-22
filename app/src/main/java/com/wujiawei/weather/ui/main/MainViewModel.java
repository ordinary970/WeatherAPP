package com.wujiawei.weather.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.wujiawei.weather.data.db.CityEntity;
import com.wujiawei.weather.data.repository.WeatherRepository;
import com.wujiawei.weather.model.WeatherBundle;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 首页状态持有者。
 * M3 起城市由数据库驱动：启动时预置城市并读取"当前选中"，
 * 之后每次 refresh 都以选中城市为准（M4 切换城市 = 改 selected 标记）。
 */
public class MainViewModel extends AndroidViewModel {

    private final MutableLiveData<UiState> uiState = new MutableLiveData<>();
    private final WeatherRepository repository;
    private final ExecutorService initExecutor = Executors.newSingleThreadExecutor();

    private CityEntity selectedCity;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = WeatherRepository.getInstance(application);
    }

    public LiveData<UiState> getUiState() {
        return uiState;
    }

    public String getCityName() {
        return selectedCity == null ? "" : selectedCity.name;
    }

    /** 启动入口：预置城市 → 取选中城市 → 拉天气。 */
    public void start() {
        uiState.setValue(UiState.loading());
        initExecutor.execute(() -> {
            selectedCity = repository.ensureDefaultCities();
            if (selectedCity == null) {
                uiState.postValue(UiState.error("没有可用的城市"));
                return;
            }
            loadSelectedCity(false);
        });
    }

    /** 拉取天气。forceRefresh=true 表示用户下拉，绕过缓存新鲜度强制拉新。 */
    public void refresh(boolean forceRefresh) {
        if (selectedCity == null) {
            start();
            return;
        }
        loadSelectedCity(forceRefresh);
    }

    private void loadSelectedCity(boolean forceRefresh) {
        // 本方法可能在 initExecutor 工作线程（start 链路）或主线程（下拉链路）被调，
        // postValue 两种线程都安全，setValue 只允许主线程
        uiState.postValue(UiState.loading());
        repository.loadWeather(selectedCity, forceRefresh,
                new WeatherRepository.LoadCallback() {
                    @Override
                    public void onSuccess(WeatherBundle bundle,
                                          WeatherRepository.UiStateSource source) {
                        // 数据层枚举 → UI 层枚举，映射关系只有这一处
                        UiState.Source uiSource;
                        switch (source) {
                            case CACHE_FRESH:
                                uiSource = UiState.Source.CACHE_FRESH;
                                break;
                            case STALE_OFFLINE:
                                uiSource = UiState.Source.STALE_OFFLINE;
                                break;
                            default:
                                uiSource = UiState.Source.NETWORK;
                                break;
                        }
                        uiState.postValue(UiState.success(bundle, uiSource));
                    }

                    @Override
                    public void onError(String message) {
                        uiState.postValue(UiState.error(message));
                    }
                });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        initExecutor.shutdown();
    }
}
