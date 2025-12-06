package com.example.snakeexplorer;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialButton btnStartGame = findViewById(R.id.btnStartGame);
        MaterialButton btnSettings = findViewById(R.id.btnSettings);
        MaterialButton btnAbout = findViewById(R.id.btnAbout);

        btnStartGame.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            startActivity(intent);
        });

        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> showAboutDialog());
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("关于游戏")
                .setMessage("贪食蛇探索生存游戏\n\n" +
                        "这是一款创新的贪食蛇游戏，结合了迷宫探索和生存挑战。\n\n" +
                        "游戏特色：\n" +
                        "• 未知的迷宫地图\n" +
                        "• 五种颜色的神秘果子\n" +
                        "• 自定义奖惩系统\n" +
                        "• 限时探索挑战\n\n" +
                        "版本: 1.0\n" +
                        "开发者: Snake Explorer Team")
                .setPositiveButton("确定", null)
                .show();
    }
}