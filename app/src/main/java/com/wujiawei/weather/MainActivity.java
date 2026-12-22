package com.wujiawei.weather;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * M0 阶段的最小骨架页：仅验证工程配置与构建链路。
 * 后续里程碑（M1-M5）逐步替换为真实天气界面。
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView textTitle = findViewById(R.id.textTitle);
        TextView textHint = findViewById(R.id.textHint);
        textTitle.setText(getString(R.string.app_name));
        textHint.setText("M0 工程骨架已就绪 · compileSdk 36 · minSdk 24 · JDK 17");
    }
}
