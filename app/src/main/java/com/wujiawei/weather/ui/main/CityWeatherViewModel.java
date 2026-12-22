package com.wujiawei.weather.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.wujiawei.weather.data.db.CityEntity;
import com.wujiawei.weather.data.repository.WeatherRepository;
import com.wujiawei.weather.model.WeatherBundle;

/**
 * 单城市页的 ViewModel：一个 ViewPager2 页对应一个实例，各自持天气状态。
 * 与 M2 的单城市版逻辑一致，只是城市来源从"写死长沙"变为构造时注入的 CityEntity。
 */
public class CityWeatherViewModel extends AndroidViewModel {

    private final MutableLiveData<UiState> uiState = new MutableLiveData<>();
    private final WeatherRepository repository;
    private final CityEntity city;

    public CityWeatherViewModel(@NonNull Application application, @NonNull CityEntity city) {
        super(application);
        this.repository = WeatherRepository.getInstance(application);
        this.city = city;
    }

    /** Fragment 用的工厂：把 CityEntity 传进构造。 */
    public static class Factory implements ViewModelProvider.Factory {
        private final Application application;
        private final CityEntity city;

        public Factory(Application application, CityEntity city) {
            this.application = application;
            this.city = city;
        }

        @NonNull
        @Override
        @SuppressWarnings("unchecked")
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new CityWeatherViewModel(application, city);
        }
    }

    public LiveData<UiState> getUiState() {
        return uiState;
    }

    public String getCityName() {
        return city.name;
    }

    public void start() {
        load(false);
    }

    /** 拉取天气。forceRefresh=true 表示下拉，绕过缓存新鲜度。 */
    public void refresh(boolean forceRefresh) {
        load(forceRefresh);
    }

    private void load(boolean forceRefresh) {
        uiState.postValue(UiState.loading());
        repository.loadWeather(city, forceRefresh,
                new WeatherRepository.LoadCallback() {
                    @Override
                    public void onSuccess(WeatherBundle bundle,
                                          WeatherRepository.UiStateSource source) {
                        uiState.postValue(UiState.success(bundle, mapSource(source)));
                    }

                    @Override
                    public void onError(String message) {
                        uiState.postValue(UiState.error(message));
                    }
                });
    }

    private static UiState.Source mapSource(WeatherRepository.UiStateSource source) {
        switch (source) {
            case CACHE_FRESH:
                return UiState.Source.CACHE_FRESH;
            case STALE_OFFLINE:
                return UiState.Source.STALE_OFFLINE;
            default:
                return UiState.Source.NETWORK;
        }
    }
}
