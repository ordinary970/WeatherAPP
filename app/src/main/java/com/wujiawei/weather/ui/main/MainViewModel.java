package com.wujiawei.weather.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.wujiawei.weather.data.db.CityEntity;
import com.wujiawei.weather.data.repository.WeatherRepository;

import java.util.List;

/**
 * 首页壳层 ViewModel：只提供城市列表 LiveData。
 * 各城市页的天气状态在 CityWeatherViewModel 里，互不干扰。
 */
public class MainViewModel extends AndroidViewModel {

    private final WeatherRepository repository;

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = WeatherRepository.getInstance(application);
    }

    public LiveData<List<CityEntity>> getCities() {
        return repository.cities();
    }
}
