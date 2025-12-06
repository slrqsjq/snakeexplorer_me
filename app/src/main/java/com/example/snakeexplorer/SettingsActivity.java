package com.example.snakeexplorer;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.snakeexplorer.models.GameSettings;
import com.example.snakeexplorer.utils.PreferencesManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class SettingsActivity extends AppCompatActivity {

    private TextInputEditText etPenalties;
    private TextInputEditText etRedReward;
    private TextInputEditText etGreenReward;
    private TextInputEditText etBlueReward;
    private TextInputEditText etYellowReward;
    private TextInputEditText etPurpleReward;
    private TextInputEditText etTimeLimit;
    private TextInputEditText etMapSize;
    private PreferencesManager preferencesManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.settings_title);
        }

        preferencesManager = new PreferencesManager(this);

        etPenalties = findViewById(R.id.etPenalties);
        etRedReward = findViewById(R.id.etRedReward);
        etGreenReward = findViewById(R.id.etGreenReward);
        etBlueReward = findViewById(R.id.etBlueReward);
        etYellowReward = findViewById(R.id.etYellowReward);
        etPurpleReward = findViewById(R.id.etPurpleReward);
        etTimeLimit = findViewById(R.id.etTimeLimit);
        etMapSize = findViewById(R.id.etMapSize);

        MaterialButton btnSave = findViewById(R.id.btnSaveSettings);
        btnSave.setOnClickListener(v -> saveSettings());

        loadSettings();
    }

    private void loadSettings() {
        GameSettings settings = preferencesManager.loadSettings();

        etPenalties.setText(String.join("\n", settings.getPenalties()));
        etRedReward.setText(settings.getRedReward());
        etGreenReward.setText(settings.getGreenReward());
        etBlueReward.setText(settings.getBlueReward());
        etYellowReward.setText(settings.getYellowReward());
        etPurpleReward.setText(settings.getPurpleReward());
        etTimeLimit.setText(String.valueOf(settings.getTimeLimit()));
        etMapSize.setText(String.valueOf(settings.getMapSize()));
    }

    private void saveSettings() {
        try {
            String penaltiesText = etPenalties.getText().toString();
            String[] penalties = penaltiesText.split("\n");

            String redReward = etRedReward.getText().toString();
            String greenReward = etGreenReward.getText().toString();
            String blueReward = etBlueReward.getText().toString();
            String yellowReward = etYellowReward.getText().toString();
            String purpleReward = etPurpleReward.getText().toString();

            int timeLimit = Integer.parseInt(etTimeLimit.getText().toString());
            int mapSize = Integer.parseInt(etMapSize.getText().toString());

            if (timeLimit < 10 || timeLimit > 600) {
                Toast.makeText(this, "时间限制应在10-600秒之间", Toast.LENGTH_SHORT).show();
                return;
            }

            if (mapSize < 20 || mapSize > 100) {
                Toast.makeText(this, "地图大小应在20-100之间", Toast.LENGTH_SHORT).show();
                return;
            }

            GameSettings settings = new GameSettings();
            settings.setPenalties(penalties);
            settings.setRedReward(redReward);
            settings.setGreenReward(greenReward);
            settings.setBlueReward(blueReward);
            settings.setYellowReward(yellowReward);
            settings.setPurpleReward(purpleReward);
            settings.setTimeLimit(timeLimit);
            settings.setMapSize(mapSize);

            preferencesManager.saveSettings(settings);
            Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show();
            finish();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "请输入有效的数字", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}