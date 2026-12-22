package com.wujiawei.weather.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.wujiawei.weather.R;
import com.wujiawei.weather.model.City;

import java.util.ArrayList;
import java.util.List;

/**
 * 城市搜索页：输入即搜（防抖 400ms）→ 候选列表 → 点击添加入库并返回。
 */
public class SearchActivity extends AppCompatActivity {

    private SearchViewModel viewModel;
    private ResultAdapter adapter;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_search);
        applyInsets();

        EditText editQuery = findViewById(R.id.editQuery);
        progress = findViewById(R.id.searchProgress);
        RecyclerView rvResults = findViewById(R.id.rvResults);
        TextView tvState = findViewById(R.id.tvSearchState);

        adapter = new ResultAdapter();
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(adapter);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        viewModel.getResults().observe(this, cities -> {
            adapter.submit(cities);
            tvState.setVisibility(cities == null || cities.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.getSearching().observe(this, busy ->
                progress.setVisibility(Boolean.TRUE.equals(busy) ? View.VISIBLE : View.GONE));
        viewModel.getAddState().observe(this, state -> {
            if (SearchViewModel.AddState.ADDED.equals(state)) {
                Toast.makeText(this,
                        getString(R.string.city_added, viewModel.getLastAddedName()),
                        Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, R.string.city_duplicated, Toast.LENGTH_SHORT).show();
            }
        });

        editQuery.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) { }

            @Override
            public void afterTextChanged(Editable s) {
                viewModel.onQueryChanged(s.toString());
            }
        });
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

    /** 搜索结果条目。 */
    private class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.Holder> {

        private final List<City> items = new ArrayList<>();

        void submit(List<City> data) {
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
                    .inflate(R.layout.item_search_city, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            City city = items.get(position);
            holder.tvName.setText(city.getName());
            holder.tvSubtitle.setText(city.getSubtitle());
            holder.itemView.setOnClickListener(v -> viewModel.addCity(city));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class Holder extends RecyclerView.ViewHolder {
            final TextView tvName;
            final TextView tvSubtitle;

            Holder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvSName);
                tvSubtitle = itemView.findViewById(R.id.tvSSubtitle);
            }
        }
    }
}
