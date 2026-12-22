package com.wujiawei.weather.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.wujiawei.weather.data.db.CityEntity;
import com.wujiawei.weather.data.repository.WeatherRepository;
import com.wujiawei.weather.util.TempFormat;

import java.util.List;

/**
 * 首页壳层 ViewModel：城市列表 LiveData + 单位切换事件。
 * 各城市页的天气状态在 CityWeatherViewModel 里，互不干扰。
 */
public class MainViewModel extends AndroidViewModel {

    private final WeatherRepository repository;
    /** 单位版本号：每次切换 +1，各城市页观察它并按缓存的状态重新渲染。 */
    private final MutableLiveData<Long> unitVersion = new MutableLiveData<>(0L);

    public MainViewModel(@NonNull Application application) {
        super(application);
        repository = WeatherRepository.getInstance(application);
    }

    public LiveData<List<CityEntity>> getCities() {
        return repository.cities();
    }

    public LiveData<Long> getUnitVersion() {
        return unitVersion;
    }

    /** 切换 ℃/℉：写偏好 + 广播版本号，页面重新渲染而不是重新请求。 */
    public void toggleUnit() {
        TempFormat.toggle(getApplication());
        Long current = unitVersion.getValue();
        unitVersion.setValue(current == null ? 1L : current + 1L);
    }
}
