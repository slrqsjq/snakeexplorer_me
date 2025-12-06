package com.example.snakeexplorer.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.snakeexplorer.models.GameSettings;

public class PreferencesManager {
    private static final String PREF_NAME = "SnakeExplorerPrefs";
    private static final String KEY_PENALTIES = "penalties";
    private static final String KEY_RED_REWARD = "red_reward";
    private static final String KEY_GREEN_REWARD = "green_reward";
    private static final String KEY_BLUE_REWARD = "blue_reward";
    private static final String KEY_YELLOW_REWARD = "yellow_reward";
    private static final String KEY_PURPLE_REWARD = "purple_reward";
    private static final String KEY_TIME_LIMIT = "time_limit";
    private static final String KEY_MAP_SIZE = "map_size";
    // 新增 Key
    private static final String KEY_SNAKE_SPEED = "snake_speed";
    private static final String KEY_CELL_SIZE = "cell_size";

    private SharedPreferences preferences;

    public PreferencesManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSettings(GameSettings settings) {
        SharedPreferences.Editor editor = preferences.edit();

        editor.putString(KEY_PENALTIES, String.join("|||", settings.getPenalties()));
        editor.putString(KEY_RED_REWARD, settings.getRedReward());
        editor.putString(KEY_GREEN_REWARD, settings.getGreenReward());
        editor.putString(KEY_BLUE_REWARD, settings.getBlueReward());
        editor.putString(KEY_YELLOW_REWARD, settings.getYellowReward());
        editor.putString(KEY_PURPLE_REWARD, settings.getPurpleReward());
        editor.putInt(KEY_TIME_LIMIT, settings.getTimeLimit());
        editor.putInt(KEY_MAP_SIZE, settings.getMapSize());

        // 保存新增参数
        editor.putInt(KEY_SNAKE_SPEED, settings.getSnakeSpeed());
        editor.putInt(KEY_CELL_SIZE, settings.getCellSize());

        editor.apply();
    }

    public GameSettings loadSettings() {
        GameSettings settings = new GameSettings();

        String penaltiesStr = preferences.getString(KEY_PENALTIES, null);
        if (penaltiesStr != null) {
            settings.setPenalties(penaltiesStr.split("\\|\\|\\|"));
        }

        settings.setRedReward(preferences.getString(KEY_RED_REWARD, "获得红宝石一颗"));
        settings.setGreenReward(preferences.getString(KEY_GREEN_REWARD, "获得绿宝石一颗"));
        settings.setBlueReward(preferences.getString(KEY_BLUE_REWARD, "获得蓝宝石一颗"));
        settings.setYellowReward(preferences.getString(KEY_YELLOW_REWARD, "获得黄宝石一颗"));
        settings.setPurpleReward(preferences.getString(KEY_PURPLE_REWARD, "获得紫宝石一颗"));
        settings.setTimeLimit(preferences.getInt(KEY_TIME_LIMIT, 120));
        settings.setMapSize(preferences.getInt(KEY_MAP_SIZE, 40));

        // 读取新增参数，如果不存在则使用 Settings 类的默认值
        settings.setSnakeSpeed(preferences.getInt(KEY_SNAKE_SPEED, settings.getSnakeSpeed()));
        settings.setCellSize(preferences.getInt(KEY_CELL_SIZE, settings.getCellSize()));

        return settings;
    }
}