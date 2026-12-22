package com.wujiawei.weather.ui.manage;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.wujiawei.weather.R;
import com.wujiawei.weather.data.db.CityEntity;
import com.wujiawei.weather.data.repository.WeatherRepository;
import com.wujiawei.weather.ui.search.SearchActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * 城市管理页：列表观察 Room LiveData；点条目切为当前城市；
 * 长按弹删除确认（最后一个不可删）；FAB 进搜索页。
 */
public class CityManageActivity extends AppCompatActivity {

    private WeatherRepository repository;
    private ManageAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_manage);
        applyInsets();

        repository = WeatherRepository.getInstance(getApplicationContext());

        RecyclerView rvCities = findViewById(R.id.rvCities);
        adapter = new ManageAdapter();
        rvCities.setLayoutManager(new LinearLayoutManager(this));
        rvCities.setAdapter(adapter);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));

        // 城市列表直接来自 Repository 的 Room LiveData，增删自动刷新
        repository.cities().observe(this, cities -> adapter.submit(cities));
    }

    private void applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
                            | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    /** 城市条目适配器。 */
    private class ManageAdapter extends RecyclerView.Adapter<ManageAdapter.Holder> {

        private final List<CityEntity> items = new ArrayList<>();

        void submit(List<CityEntity> data) {
            items.clear();
            if (data != null) {
                items.addAll(data);
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_manage_city, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            CityEntity city = items.get(position);

            holder.tvName.setText(city.name);
            // 副标题：有区县时带上，消歧同名城市
            String subtitle = city.admin2 == null || city.admin2.isEmpty()
                    ? city.admin1 + " · " + city.country
                    : city.admin2 + " · " + city.admin1 + " · " + city.country;
            holder.tvSubtitle.setText(subtitle);
            holder.tvCurrent.setVisibility(city.selected ? View.VISIBLE : View.GONE);

            // 点击：切为当前城市并返回首页（首页 LiveData 自动定位到该页）
            holder.itemView.setOnClickListener(v -> {
                repository.selectCity(city.id);
                finish();
            });

            // 长按：删除确认
            holder.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(CityManageActivity.this)
                        .setMessage(getString(R.string.manage_delete_confirm, city.name))
                        .setPositiveButton(R.string.dialog_confirm, (d, w) ->
                                repository.deleteCity(city.id,
                                        new WeatherRepository.DeleteCityCallback() {
                                            @Override
                                            public void onDeleted() { }

                                            @Override
                                            public void onRefused(String reason) {
                                                Toast.makeText(CityManageActivity.this,
                                                        reason, Toast.LENGTH_SHORT).show();
                                            }
                                        }))
                        .setNegativeButton(R.string.dialog_cancel, null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            final TextView tvName;
            final TextView tvSubtitle;
            final TextView tvCurrent;

            Holder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvMName);
                tvSubtitle = itemView.findViewById(R.id.tvMSubtitle);
                tvCurrent = itemView.findViewById(R.id.tvMCurrent);
            }
        }
    }
}
