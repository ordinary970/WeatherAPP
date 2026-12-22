package com.wujiawei.weather.ui.main;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import com.wujiawei.weather.model.HourlyItem;
import com.wujiawei.weather.util.TempFormat;

import java.util.ArrayList;
import java.util.List;

/**
 * 24 小时温度折线（自定义 View）。
 * 绘制流程：setData 缓存温度序列 → onDraw 里按 onMeasure 后的实际宽高计算坐标 →
 * 归一化 y（min/max 之间）→ 画半透明填充 + 折线 + 数据点 + 最高/最低两个标签。
 * 温度标签走 TempFormat，℃/℉ 切换后下一次 invalidate 自动换算。
 */
public class TempLineChartView extends View {

    private static final float STROKE_DP = 2.5f;
    private static final float POINT_RADIUS_DP = 2.5f;
    private static final float LABEL_SIZE_SP = 11f;
    /** 上下留白（dp）：给标签文字留空间。 */
    private static final float PAD_TOP_DP = 20f;
    private static final float PAD_BOTTOM_DP = 14f;
    private static final float PAD_H_DP = 10f;

    private final List<Double> temps = new ArrayList<>();

    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path linePath = new Path();
    private final Path fillPath = new Path();

    public TempLineChartView(Context context) {
        this(context, null);
    }

    public TempLineChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;

        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(STROKE_DP * density);
        linePaint.setColor(Color.WHITE);

        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(0x33FFFFFF);   // 白色 20%：线下方渐弱填充

        pointPaint.setStyle(Paint.Style.FILL);
        pointPaint.setColor(Color.WHITE);

        labelPaint.setColor(Color.WHITE);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTextSize(LABEL_SIZE_SP * getResources().getDisplayMetrics().scaledDensity);
    }

    /** 注入逐时数据（只取温度序列），立即重绘。 */
    public void setData(List<HourlyItem> hourly) {
        temps.clear();
        if (hourly != null) {
            for (HourlyItem item : hourly) {
                temps.add(item.getTemperature());
            }
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int n = temps.size();
        if (n < 2) {
            return;   // 点太少画不出折线
        }

        float density = getResources().getDisplayMetrics().density;
        float padL = PAD_H_DP * density;
        float padR = PAD_H_DP * density;
        float padT = PAD_TOP_DP * density;
        float padB = PAD_BOTTOM_DP * density;

        float chartW = getWidth() - padL - padR;
        float chartH = getHeight() - padT - padB;

        double min = temps.get(0);
        double max = temps.get(0);
        int minIdx = 0;
        int maxIdx = 0;
        for (int i = 1; i < n; i++) {
            double t = temps.get(i);
            if (t < min) { min = t; minIdx = i; }
            if (t > max) { max = t; maxIdx = i; }
        }
        double range = max - min;

        // 各点坐标
        float[] xs = new float[n];
        float[] ys = new float[n];
        for (int i = 0; i < n; i++) {
            xs[i] = padL + chartW * i / (n - 1);
            double normalized = range == 0 ? 0.5 : (max - temps.get(i)) / range;
            ys[i] = padT + (float) normalized * chartH;
        }

        // 填充路径：折线 + 底边闭合
        fillPath.reset();
        fillPath.moveTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) {
            fillPath.lineTo(xs[i], ys[i]);
        }
        fillPath.lineTo(xs[n - 1], padT + chartH);
        fillPath.lineTo(xs[0], padT + chartH);
        fillPath.close();
        canvas.drawPath(fillPath, fillPaint);

        // 折线
        linePath.reset();
        linePath.moveTo(xs[0], ys[0]);
        for (int i = 1; i < n; i++) {
            linePath.lineTo(xs[i], ys[i]);
        }
        canvas.drawPath(linePath, linePaint);

        // 数据点
        float r = POINT_RADIUS_DP * density;
        for (int i = 0; i < n; i++) {
            canvas.drawCircle(xs[i], ys[i], r, pointPaint);
        }

        // 最高 / 最低标签（端点上内收，避免画出屏幕）
        String maxLabel = TempFormat.formatValue(getContext(), max);
        String minLabel = TempFormat.formatValue(getContext(), min);
        float maxLabelX = clampLabelX(xs[maxIdx], maxLabel, padL, padR, labelPaint);
        float minLabelX = clampLabelX(xs[minIdx], minLabel, padL, padR, labelPaint);
        canvas.drawText(maxLabel, maxLabelX, Math.max(ys[maxIdx] - r - 4 * density, labelPaint.getTextSize()), labelPaint);
        canvas.drawText(minLabel, minLabelX, Math.min(ys[minIdx] + r + 4 * density + labelPaint.getTextSize(), getHeight() - padB / 2), labelPaint);
    }

    /** 标签横坐标防出屏：靠边时向内移动。 */
    private float clampLabelX(float pointX, String label, float padL, float padR, Paint paint) {
        float halfWidth = paint.measureText(label) / 2f;
        float left = pointX - halfWidth;
        float right = pointX + halfWidth;
        if (left < padL) {
            return padL + halfWidth;
        }
        if (right > getWidth() - padR) {
            return getWidth() - padR - halfWidth;
        }
        return pointX;
    }
}
