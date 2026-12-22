package com.wujiawei.weather.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.wujiawei.weather.R;
import com.wujiawei.weather.data.db.CityEntity;
import com.wujiawei.weather.data.repository.WeatherRepository;
import com.wujiawei.weather.ui.manage.CityManageActivity;
import com.wujiawei.weather.ui.search.SearchActivity;

import java.util.List;

/**
 * 首页壳：顶栏（城市名 + 搜索入口）+ ViewPager2 城市页容器。
 * 城市数据由 Room LiveData 驱动；翻页即切换"当前选中城市"。
 */
public class MainActivity extends AppCompatActivity {

    private MainViewModel viewModel;
    private TextView tvCity;
    private ViewPager2 pager;
    private View viewEmpty;
    private CityPagerAdapter adapter;
    private List<CityEntity> cities;
    /** 防止 observer 回调期间 setCurrentItem 再次触发翻页选中。 */
    private boolean suppressPageCallback = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        tvCity = findViewById(R.id.tvCity);
        pager = findViewById(R.id.pager);
        viewEmpty = findViewById(R.id.viewEmpty);

        applyInsets();

        // 首次启动预置城市（异步），空表时生效
        WeatherRepository.getInstance(getApplicationContext()).seedDefaultsAsync();

        adapter = new CityPagerAdapter(this);
        pager.setAdapter(adapter);
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (suppressPageCallback || cities == null || position >= cities.size()) {
                    return;
                }
                CityEntity city = cities.get(position);
                tvCity.setText(city.name + " ▸");
                // 翻页即把该城市置为"当前选中"（异步落库）
                WeatherRepository.getInstance(getApplicationContext()).selectCity(city.id);
            }
        });

        findViewById(R.id.ibSearch).setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));
        findViewById(R.id.btnEmptySearch).setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));
        tvCity.setOnClickListener(v ->
                startActivity(new Intent(this, CityManageActivity.class)));

        // 单位切换按钮：文字随当前单位更新，点击后各页用缓存状态重渲染
        TextView ibUnit = findViewById(R.id.ibUnit);
        ibUnit.setText(com.wujiawei.weather.util.TempFormat.isCelsius(this) ? "°C" : "°F");
        ibUnit.setOnClickListener(v -> {
            viewModel.toggleUnit();
            ibUnit.setText(com.wujiawei.weather.util.TempFormat.isCelsius(this) ? "°C" : "°F");
        });

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        viewModel.getCities().observe(this, this::onCitiesChanged);

        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    private void onCitiesChanged(List<CityEntity> newCities) {
        boolean empty = newCities == null || newCities.isEmpty();
        viewEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        pager.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (empty) {
            return;
        }
        this.cities = newCities;
        adapter.setCities(newCities);

        // 定位到选中城市（首次进入 / 管理页返回后恢复）
        int selectedIndex = 0;
        for (int i = 0; i < newCities.size(); i++) {
            if (newCities.get(i).selected) {
                selectedIndex = i;
                break;
            }
        }
        tvCity.setText(newCities.get(selectedIndex).name + " ▸");
        if (pager.getCurrentItem() != selectedIndex) {
            suppressPageCallback = true;
            pager.setCurrentItem(selectedIndex, false);
            suppressPageCallback = false;
        }
    }

    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    /** ViewPager2 适配器：每页一个城市天气 Fragment。 */
    private static class CityPagerAdapter extends androidx.viewpager2.adapter.FragmentStateAdapter {

        private List<CityEntity> cities = java.util.Collections.emptyList();

        CityPagerAdapter(@NonNull AppCompatActivity activity) {
            super(activity);
        }

        void setCities(List<CityEntity> cities) {
            this.cities = cities == null ? java.util.Collections.emptyList() : cities;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public androidx.fragment.app.Fragment createFragment(int position) {
            CityEntity c = cities.get(position);
            return CityWeatherFragment.newInstance(
                    c.id, c.name, c.admin1, c.country, c.latitude, c.longitude);
        }

        @Override
        public int getItemCount() {
            return cities.size();
        }
    }
}
