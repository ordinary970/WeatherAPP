package com.wujiawei.weather.ui.search;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.wujiawei.weather.data.repository.WeatherRepository;
import com.wujiawei.weather.model.City;

import java.util.List;

/**
 * 城市搜索 ViewModel：400ms 防抖 + 结果/状态两个 LiveData。
 * 防抖目的：用户连续输入时只对"停顿后的词"发请求，避免接口被打爆。
 */
public class SearchViewModel extends AndroidViewModel {

    public static final long DEBOUNCE_MILLIS = 400L;

    private final WeatherRepository repository;
    private final Handler debounceHandler = new Handler(Looper.getMainLooper());

    private final MutableLiveData<List<City>> results = new MutableLiveData<>();
    private final MutableLiveData<Boolean> searching = new MutableLiveData<>(false);
    private final MutableLiveData<String> message = new MutableLiveData<>();

    public SearchViewModel(@NonNull Application application) {
        super(application);
        repository = WeatherRepository.getInstance(application);
    }

    public LiveData<List<City>> getResults() { return results; }
    public LiveData<Boolean> getSearching() { return searching; }
    public LiveData<String> getMessage() { return message; }

    /** 输入变化入口：空文本清结果，非空文本防抖 400ms 后发请求。 */
    public void onQueryChanged(String query) {
        debounceHandler.removeCallbacksAndMessages(null);
        if (query == null || query.trim().isEmpty()) {
            results.setValue(java.util.Collections.emptyList());
            searching.setValue(false);
            return;
        }
        String trimmed = query.trim();
        debounceHandler.postDelayed(() -> doSearch(trimmed), DEBOUNCE_MILLIS);
    }

    private void doSearch(String query) {
        searching.setValue(true);
        repository.searchCities(query, new WeatherRepository.SearchCallback() {
            @Override
            public void onSuccess(List<City> cities) {
                searching.postValue(false);
                results.postValue(cities);
                if (cities.isEmpty()) {
                    message.postValue("EMPTY");
                }
            }

            @Override
            public void onError(String msg) {
                searching.postValue(false);
                results.postValue(java.util.Collections.emptyList());
                message.postValue("ERROR");
            }
        });
    }

    /** 添加城市：结果回调经 LiveData 通知界面 Toast。 */
    public interface AddState { String ADDED = "ADDED", DUPLICATED = "DUPLICATED"; }

    private final MutableLiveData<String> addState = new MutableLiveData<>();

    public LiveData<String> getAddState() { return addState; }

    private volatile String lastAddedName = "";

    public String getLastAddedName() {
        return lastAddedName;
    }

    public void addCity(City city) {
        com.wujiawei.weather.data.db.CityEntity entity =
                new com.wujiawei.weather.data.db.CityEntity();
        entity.name = city.getName();
        entity.admin1 = city.getAdmin1();
        entity.admin2 = city.getAdmin2();
        entity.country = city.getCountryDisplay();
        entity.latitude = city.getLatitude();
        entity.longitude = city.getLongitude();
        repository.addCity(entity, new WeatherRepository.AddCityCallback() {
            @Override
            public void onAdded() {
                lastAddedName = entity.name;
                addState.postValue(AddState.ADDED);
            }

            @Override
            public void onDuplicate() {
                addState.postValue(AddState.DUPLICATED);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        debounceHandler.removeCallbacksAndMessages(null);
    }
}
