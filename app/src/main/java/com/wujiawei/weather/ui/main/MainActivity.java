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
 * 棣栭〉锛氬疄鏃跺ぉ姘斿崱 + 涓夋€佸垏鎹?+ 涓嬫媺鍒锋柊銆? * 鍙仛娓叉煋锛氭墍鏈変笟鍔″垽鏂湪 ViewModel 涓?Repository锛堝崟鍚戞暟鎹祦锛孶I 涓嶆寔鏁版嵁锛夈€? */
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

        viewModel.refresh(false);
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
    }

    /** edge-to-edge锛氭牴甯冨眬鍚冩帀绯荤粺鏍?insets锛岃儗鏅欢浼稿埌鐘舵€佹爮鍚庨潰銆?*/
    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        // 鑳屾櫙鏄繁鑹叉笎鍙橈紝鐘舵€佹爮鍥炬爣淇濇寔鐧借壊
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

    /** 涓夋€佹覆鏌擄細鍙垏鎹㈠彲瑙佹€т笌濉暟鎹紝鏃犱笟鍔￠€昏緫銆?*/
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
                bindWeather(state.getData());
                break;
            case LOADING:
            default:
                // 鍔犺浇涓笉鍔犺浆鍦堬細SwipeRefresh 鐨勬寚绀哄櫒鎴栧眳涓?ProgressBar 浜岄€変竴宸茶鐩?                break;
        }
    }

    private void bindWeather(WeatherBundle bundle) {
        tvCity.setText(viewModel.getCityName());

        com.wujiawei.weather.model.CurrentWeather now = bundle.getCurrent();

        int code = now.getWeatherCode();
        tvTemp.setText(Math.round(now.getTemperature()) + "掳");
        tvDesc.setText(WmoCodeMapper.desc(code)
                + " 路 浣撴劅 " + Math.round(now.getApparentTemp()) + "掳");
        tvHumidity.setText(now.getHumidity() + "%");
        tvWind.setText(now.getWindDirText() + " " + Math.round(now.getWindSpeed()) + " km/h");
        tvPressure.setText(Math.round(now.getPressure()) + " hPa");
        tvPrecip.setText(String.format(Locale.getDefault(), "%.1f mm", now.getPrecipitation()));
        tvUpdated.setText("鏇存柊浜?" + updateTimeFormat.format(new Date(bundle.getFetchedAt())));

        DailyItem today = bundle.getDaily().isEmpty() ? null : bundle.getDaily().get(0);
        if (today != null) {
            tvRange.setText("鏈€楂?" + Math.round(today.getTempMax())
                    + "掳 路 鏈€浣?" + Math.round(today.getTempMin()) + "掳");
        } else {
            tvRange.setText("");
        }

        applyBackground(code, now.isDay());
    }

    /** 鍩虹鐗堝姩鎬佽儗鏅細鎸夊ぉ姘斿ぇ绫?+ 鏄煎閫夋笎鍙橈紝M5 鎵╁埌瀹屾暣 5 濂椼€?*/
    private void applyBackground(int code, boolean isDay) {
        int resId;
        WmoCodeMapper.Category category = WmoCodeMapper.category(code);
        switch (category) {
            case CLEAR:
            case PARTLY_CLOUDY:
                resId = isDay ? R.drawable.bg_day_clear : R.drawable.bg_night_clear;
                break;
            default:
                // 闃?/ 闆?/ 闆?/ 闆?/ 鏈煡 鈫?鐏拌摑閫氱敤
                resId = R.drawable.bg_overcast;
                break;
        }
        root.setBackgroundResource(resId);
    }
}
