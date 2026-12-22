package com.wujiawei.weather.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.wujiawei.weather.R;
import com.wujiawei.weather.model.CurrentWeather;
import com.wujiawei.weather.model.DailyItem;
import com.wujiawei.weather.model.WeatherBundle;
import com.wujiawei.weather.util.TempFormat;
import com.wujiawei.weather.util.WmoCodeMapper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 单城市天气页：ViewPager2 的一页。
 * 渲染逻辑与 M2 版 MainActivity 相同（三态 + 数据绑定 + 背景切换），
 * 城市由 newInstance 注入，各页有独立的 CityWeatherViewModel。
 */
public class CityWeatherFragment extends Fragment {

    private static final String ARG_ID = "city_id";
    private static final String ARG_NAME = "city_name";
    private static final String ARG_ADMIN1 = "city_admin1";
    private static final String ARG_COUNTRY = "city_country";
    private static final String ARG_LAT = "city_lat";
    private static final String ARG_LON = "city_lon";

    private CityWeatherViewModel viewModel;
    private SwipeRefreshLayout swipeRefresh;
    private View viewLoading;
    private View viewError;
    private View viewContent;
    private TextView tvError;
    private TextView tvTemp;
    private TextView tvDesc;
    private TextView tvRange;
    private TextView tvHumidity;
    private TextView tvWind;
    private TextView tvPressure;
    private TextView tvPrecip;
    private TextView tvUpdated;
    private RecyclerView rvHourly;
    private RecyclerView rvDaily;
    private HourlyAdapter hourlyAdapter;
    private DailyAdapter dailyAdapter;
    private TempLineChartView tempChart;
    private View root;

    /** 最近一次渲染的状态：单位切换时用它重新渲染，不发请求。 */
    private UiState lastState;

    private final SimpleDateFormat updateTimeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public static CityWeatherFragment newInstance(
            long id, String name, String admin1, String country, double lat, double lon) {
        CityWeatherFragment fragment = new CityWeatherFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, id);
        args.putString(ARG_NAME, name);
        args.putString(ARG_ADMIN1, admin1);
        args.putString(ARG_COUNTRY, country);
        args.putDouble(ARG_LAT, lat);
        args.putDouble(ARG_LON, lon);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_weather, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        setupViewModel();
        setupPullToRefresh();
        viewModel.start();
    }

    private void bindViews(View view) {
        root = view.findViewById(R.id.root);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        viewLoading = view.findViewById(R.id.viewLoading);
        viewError = view.findViewById(R.id.viewError);
        viewContent = view.findViewById(R.id.viewContent);
        tvError = view.findViewById(R.id.tvError);
        tvTemp = view.findViewById(R.id.tvTemp);
        tvDesc = view.findViewById(R.id.tvDesc);
        tvRange = view.findViewById(R.id.tvRange);
        tvHumidity = view.findViewById(R.id.tvHumidity);
        tvWind = view.findViewById(R.id.tvWind);
        tvPressure = view.findViewById(R.id.tvPressure);
        tvPrecip = view.findViewById(R.id.tvPrecip);
        tvUpdated = view.findViewById(R.id.tvUpdated);
        rvHourly = view.findViewById(R.id.rvHourly);
        rvDaily = view.findViewById(R.id.rvDaily);
        tempChart = view.findViewById(R.id.tempChart);

        hourlyAdapter = new HourlyAdapter();
        rvHourly.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        rvHourly.setAdapter(hourlyAdapter);

        dailyAdapter = new DailyAdapter();
        rvDaily.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDaily.setAdapter(dailyAdapter);
    }

    private void setupViewModel() {
        Bundle args = requireArguments();
        com.wujiawei.weather.data.db.CityEntity city = new com.wujiawei.weather.data.db.CityEntity();
        city.id = args.getLong(ARG_ID);
        city.name = args.getString(ARG_NAME, "");
        city.admin1 = args.getString(ARG_ADMIN1, "");
        city.country = args.getString(ARG_COUNTRY, "");
        city.latitude = args.getDouble(ARG_LAT);
        city.longitude = args.getDouble(ARG_LON);
        city.selected = true;   // 展示中的页即当前城市

        viewModel = new ViewModelProvider(this,
                new CityWeatherViewModel.Factory(requireActivity().getApplication(), city))
                .get(CityWeatherViewModel.class);
        viewModel.getUiState().observe(getViewLifecycleOwner(), this::render);

        // 单位切换（℃/℉）：观察 Activity 级 MainViewModel 的版本号，用缓存状态重渲染
        new ViewModelProvider(requireActivity()).get(MainViewModel.class)
                .getUnitVersion().observe(getViewLifecycleOwner(), version -> {
                    if (lastState != null) {
                        render(lastState);
                    }
                });
    }

    private void setupPullToRefresh() {
        swipeRefresh.setColorSchemeColors(0xFF4A90D9);
        swipeRefresh.setOnRefreshListener(() -> viewModel.refresh(true));
        viewError.findViewById(R.id.btnRetry).setOnClickListener(v -> viewModel.refresh(true));
        // 关键修复：SwipeRefresh 只检查直接子 View（FrameLayout），它自己永不滚动，
        // 于是"页面滑到一半也能拉出刷新"。把滚动判断委托给真正的内容 ScrollView：
        // 已滚离顶部时不再拦截手势，回到顶部才允许下拉刷新。
        swipeRefresh.setOnChildScrollUpCallback((parent, child) ->
                viewContent.canScrollVertically(-1));
    }

    /** 三态渲染：只切换可见性与填数据；同时缓存 lastState 供单位切换重渲染。 */
    private void render(UiState state) {
        lastState = state;
        viewLoading.setVisibility(state.getStatus() == UiState.Status.LOADING ? View.VISIBLE : View.GONE);
        viewError.setVisibility(state.getStatus() == UiState.Status.ERROR ? View.VISIBLE : View.GONE);
        viewContent.setVisibility(state.getStatus() == UiState.Status.SUCCESS ? View.VISIBLE : View.GONE);

        switch (state.getStatus()) {
            case ERROR:
                tvError.setText(state.getMessage());
                swipeRefresh.setRefreshing(false);
                break;
            case SUCCESS:
                swipeRefresh.setRefreshing(false);
                bindWeather(state);
                break;
            default:
                break;
        }
    }

    private void bindWeather(UiState state) {
        WeatherBundle bundle = state.getData();
        if (bundle == null) {
            return;
        }
        CurrentWeather now = bundle.getCurrent();
        int code = now.getWeatherCode();
        tvTemp.setText(TempFormat.format(requireContext(), now.getTemperature()));
        tvDesc.setText(WmoCodeMapper.desc(code)
                + " · 体感 " + TempFormat.format(requireContext(), now.getApparentTemp()));
        tvHumidity.setText(now.getHumidity() + "%");
        tvWind.setText(now.getWindDirText() + " " + Math.round(now.getWindSpeed()) + " km/h");
        tvPressure.setText(Math.round(now.getPressure()) + " hPa");
        tvPrecip.setText(String.format(Locale.getDefault(), "%.1f mm", now.getPrecipitation()));
        tvUpdated.setText(statusLineText(state.getSource(), bundle.getFetchedAt()));

        DailyItem today = bundle.getDaily().isEmpty() ? null : bundle.getDaily().get(0);
        tvRange.setText(today == null ? ""
                : "最高 " + TempFormat.format(requireContext(), today.getTempMax())
                        + " · 最低 " + TempFormat.format(requireContext(), today.getTempMin()));

        tempChart.setData(bundle.getHourly());
        hourlyAdapter.submit(bundle.getHourly());
        dailyAdapter.submit(bundle.getDaily());

        applyBackground(code, now.isDay());
    }

    /** 状态条文案：来源决定前缀。 */
    private String statusLineText(UiState.Source source, long fetchedAt) {
        String time = updateTimeFormat.format(new Date(fetchedAt));
        switch (source) {
            case STALE_OFFLINE:
                return "离线 · 更新于 " + time;
            case CACHE_FRESH:
                return "缓存 · 更新于 " + time;
            default:
                return "更新于 " + time;
        }
    }

    /** 动态背景：按天气大类 + 昼夜选渐变（完整套系：晴日/晴夜/阴雨/雪/雾）。 */
    private void applyBackground(int code, boolean isDay) {
        int resId;
        WmoCodeMapper.Category category = WmoCodeMapper.category(code);
        switch (category) {
            case CLEAR:
            case PARTLY_CLOUDY:
                resId = isDay ? R.drawable.bg_day_clear : R.drawable.bg_night_clear;
                break;
            case SNOW:
                resId = R.drawable.bg_snow;
                break;
            case FOG:
                resId = R.drawable.bg_fog;
                break;
            default:
                // 阴 / 雾雨 / 雨 / 雷暴 / 未知 → 灰蓝通用
                resId = R.drawable.bg_overcast;
                break;
        }
        root.setBackgroundResource(resId);
    }
}
