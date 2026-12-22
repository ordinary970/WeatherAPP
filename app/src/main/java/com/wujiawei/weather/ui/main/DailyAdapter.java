package com.wujiawei.weather.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.wujiawei.weather.R;
import com.wujiawei.weather.model.DailyItem;
import com.wujiawei.weather.util.TempFormat;
import com.wujiawei.weather.util.WmoCodeMapper;

import java.util.ArrayList;
import java.util.List;

/** 7 天预报纵向列表，首行显示"今天"。 */
public class DailyAdapter extends RecyclerView.Adapter<DailyAdapter.Holder> {

    private final List<DailyItem> items = new ArrayList<>();

    public void submit(List<DailyItem> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_daily, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        DailyItem item = items.get(position);
        holder.tvDate.setText(position == 0 ? "今天" : item.getShortDate());
        holder.tvDesc.setText(WmoCodeMapper.desc(item.getWeatherCode()));
        holder.tvMax.setText(TempFormat.format(holder.itemView.getContext(), item.getTempMax()));
        holder.tvMin.setText(TempFormat.format(holder.itemView.getContext(), item.getTempMin()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView tvDate;
        final TextView tvDesc;
        final TextView tvMax;
        final TextView tvMin;

        Holder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDDate);
            tvDesc = itemView.findViewById(R.id.tvDDesc);
            tvMax = itemView.findViewById(R.id.tvDMax);
            tvMin = itemView.findViewById(R.id.tvDMin);
        }
    }
}
