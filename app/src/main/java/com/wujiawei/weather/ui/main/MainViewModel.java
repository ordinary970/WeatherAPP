package com.wujiawei.weather.ui.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.wujiawei.weather.data.repository.WeatherRepository;
import com.wujiawei.weather.model.City;

/**
 * 首页状态持有者：持UiState，处理刷新动作。
 * 配置变更（旋转）时 ViewModel 存活，不重复请求——官方架构指南要求的关键点。
 */
public class MainViewModel extends AndroidViewModel {

    private final MutableLiveData<UiState> uiState = new MutableLiveData<>();
    private final WeatherRepository repository = WeatherRepository.getInstance();

    // M2 阶段默认城市为长沙；M4 起由城市列表与"当前选中"标记驱动
    private String cityName = "长沙";
    private double latitude = 28.19;
    private double longitude = 112.98;

    public MainViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<UiState> getUiState() {
        return uiState;
    }

    public String getCityName() {
        return cityName;
    }

    /** 拉取天气。forceRefresh=true 表示用户下拉，M3 起将绕过缓存新鲜度。 */
    public void refresh(boolean forceRefresh) {
        uiState.setValue(UiState.loading());
        repository.loadWeather(cityName, latitude, longitude, forceRefresh,
                new WeatherRepository.LoadCallback() {
                    @Override
                    public void onSuccess(com.wujiawei.weather.model.WeatherBundle bundle) {
                        // 回调在工作线程，必须 postValue 切到主线程
                        uiState.postValue(UiState.success(bundle));
                    }

                    @Override
                    public void onError(String message) {
                        uiState.postValue(UiState.error(message));
                    }
                });
    }

    /** M4 城市切换入口：换城市后立即拉取。 */
    public void selectCity(City city) {
        cityName = city.getName();
        latitude = city.getLatitude();
        longitude = city.getLongitude();
        refresh(false);
    }
}
