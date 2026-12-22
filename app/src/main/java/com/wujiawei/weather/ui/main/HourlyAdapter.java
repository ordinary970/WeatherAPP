package com.wujiawei.weather.ui.main;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.wujiawei.weather.R;
import com.wujiawei.weather.model.HourlyItem;
import com.wujiawei.weather.util.TempFormat;

import java.util.ArrayList;
import java.util.List;

/**
 * 24 小时逐时横向列表。首项时间显示"现在"（数据窗口即从当前小时起）。
 * 与 M5 的温度折线共用同一份 HourlyItem 数据源。
 */
public class HourlyAdapter extends RecyclerView.Adapter<HourlyAdapter.Holder> {

    private final List<HourlyItem> items = new ArrayList<>();

    public void submit(List<HourlyItem> data) {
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
                .inflate(R.layout.item_hourly, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        HourlyItem item = items.get(position);
        String timeText = position == 0 ? "现在" : item.getShortTime();
        holder.tvTime.setText(timeText);
        holder.tvTemp.setText(TempFormat.format(holder.itemView.getContext(),
                item.getTemperature()));
        // 降水概率 0% 不刷存在感，显示占位杠
        String prob = item.getPrecipProb() > 0 ? item.getPrecipProb() + "%" : "—";
        holder.tvProb.setText(prob);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView tvTime;
        final TextView tvTemp;
        final TextView tvProb;

        Holder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvHTime);
            tvTemp = itemView.findViewById(R.id.tvHTemp);
            tvProb = itemView.findViewById(R.id.tvHProb);
        }
    }
}
