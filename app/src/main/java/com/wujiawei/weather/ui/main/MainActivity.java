package com.wujiawei.weather.ui.main;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.wujiawei.weather.R;
import com.wujiawei.weather.model.CurrentWeather;
import com.wujiawei.weather.model.DailyItem;
import com.wujiawei.weather.model.WeatherBundle;
import com.wujiawei.weather.util.WmoCodeMapper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 首页：实时天气卡 + 三态切换 + 下拉刷新。
 * 只做渲染：所有业务判断在 ViewModel 与 Repository（单向数据流，UI 不持数据）。
 */
public class MainActivity extends AppCompatActivity {

    private MainViewModel viewModel;
    private SwipeRefreshLayout swipeRefresh;
    private View viewLoading;
    private View viewError;
    private View viewContent;
    private TextView tvError;
    private TextView tvCity;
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
    private View root;

    private final SimpleDateFormat updateTimeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        bindViews();
        applyInsets();
        setupViewModel();
        setupPullToRefresh();

        viewModel.start();
    }

    private void bindViews() {
        root = findViewById(R.id.root);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        viewLoading = findViewById(R.id.viewLoading);
        viewError = findViewById(R.id.viewError);
        viewContent = findViewById(R.id.viewContent);
        tvError = findViewById(R.id.tvError);
        tvCity = findViewById(R.id.tvCity);
        tvTemp = findViewById(R.id.tvTemp);
        tvDesc = findViewById(R.id.tvDesc);
        tvRange = findViewById(R.id.tvRange);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvWind = findViewById(R.id.tvWind);
        tvPressure = findViewById(R.id.tvPressure);
        tvPrecip = findViewById(R.id.tvPrecip);
        tvUpdated = findViewById(R.id.tvUpdated);
        rvHourly = findViewById(R.id.rvHourly);
        rvDaily = findViewById(R.id.rvDaily);

        hourlyAdapter = new HourlyAdapter();
        LinearLayoutManager hourlyLayout = new LinearLayoutManager(
                this, LinearLayoutManager.HORIZONTAL, false);
        rvHourly.setLayoutManager(hourlyLayout);
        rvHourly.setAdapter(hourlyAdapter);

        dailyAdapter = new DailyAdapter();
        rvDaily.setLayoutManager(new LinearLayoutManager(this));
        rvDaily.setAdapter(dailyAdapter);
    }

    /** edge-to-edge：根布局吃掉系统栏 insets，背景延伸到状态栏后面。 */
    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        // 背景是深色渐变，状态栏图标保持白色
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        viewModel.getUiState().observe(this, this::render);
    }

    private void setupPullToRefresh() {
        swipeRefresh.setColorSchemeColors(0xFF4A90D9);
        swipeRefresh.setOnRefreshListener(() -> viewModel.refresh(true));
        findViewById(R.id.btnRetry).setOnClickListener(v -> viewModel.refresh(true));
    }

    /** 三态渲染：只切换可见性与填数据，无业务逻辑。 */
    private void render(UiState state) {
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
            case LOADING:
            default:
                // 居中 ProgressBar 已覆盖加载态，无需额外处理
                break;
        }
    }

    private void bindWeather(UiState state) {
        WeatherBundle bundle = state.getData();
        if (bundle == null) {
            return;
        }
        tvCity.setText(viewModel.getCityName());

        CurrentWeather now = bundle.getCurrent();
        int code = now.getWeatherCode();
        tvTemp.setText(Math.round(now.getTemperature()) + "°");
        tvDesc.setText(WmoCodeMapper.desc(code)
                + " · 体感 " + Math.round(now.getApparentTemp()) + "°");
        tvHumidity.setText(now.getHumidity() + "%");
        tvWind.setText(now.getWindDirText() + " " + Math.round(now.getWindSpeed()) + " km/h");
        tvPressure.setText(Math.round(now.getPressure()) + " hPa");
        tvPrecip.setText(String.format(Locale.getDefault(), "%.1f mm", now.getPrecipitation()));
        tvUpdated.setText(statusLineText(state.getSource(), bundle.getFetchedAt()));

        DailyItem today = bundle.getDaily().isEmpty() ? null : bundle.getDaily().get(0);
        if (today != null) {
            tvRange.setText("最高 " + Math.round(today.getTempMax())
                    + "° · 最低 " + Math.round(today.getTempMin()) + "°");
        } else {
            tvRange.setText("");
        }

        hourlyAdapter.submit(bundle.getHourly());
        dailyAdapter.submit(bundle.getDaily());

        applyBackground(code, now.isDay());
    }

    /** 状态条文案：来源决定前缀，UI 只做映射不做判断。 */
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

    /** 基础版动态背景：按天气大类 + 昼夜选渐变，M5 扩到完整 5 套。 */
    private void applyBackground(int code, boolean isDay) {
        int resId;
        WmoCodeMapper.Category category = WmoCodeMapper.category(code);
        switch (category) {
            case CLEAR:
            case PARTLY_CLOUDY:
                resId = isDay ? R.drawable.bg_day_clear : R.drawable.bg_night_clear;
                break;
            default:
                // 阴 / 雾 / 雨 / 雪 / 未知 → 灰蓝通用
                resId = R.drawable.bg_overcast;
                break;
        }
        root.setBackgroundResource(resId);
    }
}
