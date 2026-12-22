package com.wujiawei.weather.data.repository;

import android.content.Context;

import com.wujiawei.weather.data.db.AppDatabase;
import com.wujiawei.weather.data.db.CityEntity;
import com.wujiawei.weather.data.db.WeatherCacheEntity;
import com.wujiawei.weather.data.remote.HttpUtil;
import com.wujiawei.weather.data.remote.WeatherApi;
import com.wujiawei.weather.data.remote.WeatherParser;
import com.wujiawei.weather.model.WeatherBundle;
import com.wujiawei.weather.util.CachePolicy;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 天气数据唯一入口（单一数据源）。
 * M3 起缓存三层逻辑：
 *   1. 非强制刷新且缓存新鲜（30 分钟内）→ 直接命中，不发网络请求；
 *   2. 否则走网络，成功后覆盖写缓存；
 *   3. 网络失败但存在过缓存 → 回退展示过期数据，标记 STALE_OFFLINE；
 *      连缓存都没有 → 才报错误态。
 * 新鲜度判断收敛在本类（UI 不感知缓存存在），策略本身在 CachePolicy 供单测覆盖。
 */
public class WeatherRepository {

    private static volatile WeatherRepository instance;

    public static WeatherRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (WeatherRepository.class) {
                if (instance == null) {
                    instance = new WeatherRepository(
                            AppDatabase.getInstance(context.getApplicationContext()));
                }
            }
        }
        return instance;
    }

    /** 缓存留存上限：超过 7 天的记录在写入时顺手清理。 */
    private static final long CACHE_RETENTION_MILLIS = 7L * 24 * 60 * 60 * 1000;

    private final AppDatabase db;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    private WeatherRepository(AppDatabase db) {
        this.db = db;
    }

    /** 数据回调：onSuccess 带来源标记；均在工作线程触发。 */
    public interface LoadCallback {
        void onSuccess(WeatherBundle bundle, UiStateSource source);
        void onError(String message);
    }

    /** 与 UI 层的 UiState.Source 解耦的来源枚举（避免数据层反向依赖 ui 包）。 */
    public enum UiStateSource { NETWORK, CACHE_FRESH, STALE_OFFLINE }

    /** 首次启动预置城市（长沙默认选中 + 北京），返回当前选中城市。
     *  同步方法：调用方（ViewModel 启动逻辑）已在工作线程，避免竞态。 */
    public CityEntity ensureDefaultCities() {
        if (db.cityDao().count() == 0) {
            CityEntity changsha = new CityEntity();
            changsha.name = "长沙"; changsha.admin1 = "湖南省"; changsha.country = "中国";
            changsha.latitude = 28.19; changsha.longitude = 112.98;
            changsha.sortOrder = 0; changsha.selected = true;
            db.cityDao().insert(changsha);

            CityEntity beijing = new CityEntity();
            beijing.name = "北京"; beijing.admin1 = "北京市"; beijing.country = "中国";
            beijing.latitude = 39.90; beijing.longitude = 116.40;
            beijing.sortOrder = 1; beijing.selected = false;
            db.cityDao().insert(beijing);
        }
        return db.cityDao().getSelected();
    }

    /** 加载某城市天气：缓存优先 + 网络回填 + 失败回退，见类注释。 */
    public void loadWeather(CityEntity city, boolean forceRefresh, LoadCallback callback) {
        executor.execute(() -> {
            WeatherCacheEntity cached = db.cacheDao().get(city.id);
            long now = System.currentTimeMillis();

            // ① 新鲜缓存直接命中（forceRefresh=true 时跳过，即下拉强制拉新）
            if (!forceRefresh && cached != null && CachePolicy.isFresh(cached.fetchedAt, now)) {
                WeatherBundle bundle = parseSafely(cached.rawJson, cached.fetchedAt);
                if (bundle != null) {
                    callback.onSuccess(bundle, UiStateSource.CACHE_FRESH);
                    return;
                }
                // 缓存内容损坏（如历史格式变更）→ 当作无缓存继续走网络
            }

            // ② 请求网络
            try {
                String json = HttpUtil.get(WeatherApi.forecastUrl(city.latitude, city.longitude));
                WeatherBundle bundle = WeatherParser.parseForecast(json);
                db.cacheDao().upsert(new WeatherCacheEntity(city.id, json, bundle.getFetchedAt()));
                db.cacheDao().pruneOlderThan(now - CACHE_RETENTION_MILLIS);
                callback.onSuccess(bundle, UiStateSource.NETWORK);
            } catch (Exception e) {
                // ③ 失败回退：有过期缓存就展示并标记离线，否则才进入错误态
                if (cached != null) {
                    WeatherBundle bundle = parseSafely(cached.rawJson, cached.fetchedAt);
                    if (bundle != null) {
                        callback.onSuccess(bundle, UiStateSource.STALE_OFFLINE);
                        return;
                    }
                }
                callback.onError(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        });
    }

    private WeatherBundle parseSafely(String rawJson, long fetchedAt) {
        try {
            WeatherBundle bundle = WeatherParser.parseForecast(rawJson);
            // 命中缓存时以库里的 fetchedAt 为准（网络版的抓取时间不适用）
            return new WeatherBundle(bundle.getCurrent(), bundle.getHourly(),
                    bundle.getDaily(), bundle.getTimezone(), fetchedAt);
        } catch (Exception e) {
            return null;
        }
    }

    /** 供 ViewModel 启动时取当前选中城市（同步，调用方须在工作线程）。 */
    public CityEntity getSelectedCitySync() {
        return db.cityDao().getSelected();
    }

    // ==================== M4：多城市能力 ====================

    /** 城市列表 LiveData：首页 ViewPager 与管理页共用。 */
    public androidx.lifecycle.LiveData<java.util.List<CityEntity>> cities() {
        return db.cityDao().getAllLive();
    }

    /** 首次启动预置城市（异步版，主线程可调）：空表时写入长沙+北京。 */
    public void seedDefaultsAsync() {
        executor.execute(this::ensureDefaultCities);
    }

    /** 城市搜索回调。 */
    public interface SearchCallback {
        void onSuccess(java.util.List<com.wujiawei.weather.model.City> cities);
        void onError(String message);
    }

    /** 城市搜索：Geocoding 中文关键词 → 候选城市列表。 */
    public void searchCities(String query, SearchCallback callback) {
        executor.execute(() -> {
            try {
                callback.onSuccess(WeatherParser.parseCities(
                        HttpUtil.get(WeatherApi.geocodingUrl(query))));
            } catch (Exception e) {
                callback.onError(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        });
    }

    /** 添加城市回调：重复添加会被拒。 */
    public interface AddCityCallback {
        void onAdded();
        void onDuplicate();
    }

    /** 添加城市：查重 → 追加到列表尾部（不选中，不打断当前浏览）。 */
    public void addCity(CityEntity city, AddCityCallback callback) {
        executor.execute(() -> {
            CityEntity dup = db.cityDao().findByName(city.name, city.admin1);
            if (dup != null) {
                callback.onDuplicate();
                return;
            }
            city.sortOrder = db.cityDao().count();
            city.selected = false;
            db.cityDao().insert(city);
            callback.onAdded();
        });
    }

    /** 删除城市回调。 */
    public interface DeleteCityCallback {
        void onDeleted();
        void onRefused(String reason);
    }

    /** 删除城市：最后一个不可删；删的是选中城市时把选中转移到剩余第一个。 */
    public void deleteCity(long cityId, DeleteCityCallback callback) {
        executor.execute(() -> {
            if (db.cityDao().count() <= 1) {
                callback.onRefused("至少保留一个城市");
                return;
            }
            CityEntity target = db.cityDao().getById(cityId);
            db.cityDao().delete(cityId);   // 缓存表外键级联清理
            if (target != null && target.selected) {
                java.util.List<CityEntity> rest = db.cityDao().getAll();
                if (!rest.isEmpty()) {
                    db.cityDao().setSelected(rest.get(0).id);
                }
            }
            callback.onDeleted();
        });
    }

    /** 切换选中城市（ViewPager 翻页时调用，异步落库）。 */
    public void selectCity(long cityId) {
        executor.execute(() -> db.cityDao().setSelected(cityId));
    }
}
