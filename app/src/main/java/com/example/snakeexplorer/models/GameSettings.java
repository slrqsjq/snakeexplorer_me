package com.example.snakeexplorer.models;

import android.graphics.Color;
import java.util.Random;

public class GameSettings {
    private String[] penalties;
    private String redReward;
    private String greenReward;
    private String blueReward;
    private String yellowReward;
    private String purpleReward;
    private int timeLimit;
    private int mapSize;

    private int snakeSpeed;
    private int cellSize;

    public GameSettings() {
        penalties = new String[]{
                "做10个深蹲", "朗读一首诗", "唱一首歌", "做20个俯卧撑", "跳绳100下"
        };
        redReward = "获得红宝石一颗";
        greenReward = "获得绿宝石一颗";
        blueReward = "获得蓝宝石一颗";
        yellowReward = "获得黄宝石一颗";
        purpleReward = "获得紫宝石一颗";
        timeLimit = 120;
        mapSize = 40; // 地图大小 40x40 比较适中

        // 优化后的默认参数
        // 250ms 比较平缓，不容易撞
        this.snakeSpeed = 250;
        // 60px 格子在大多数手机上看起来比较舒服，且渲染压力小
        this.cellSize = 60;
    }

    // --- 以下 Getters/Setters 保持不变，直接复制即可 ---
    public String[] getPenalties() { return penalties; }
    public void setPenalties(String[] penalties) { this.penalties = penalties; }

    public String getRandomPenalty() {
        if (penalties == null || penalties.length == 0) return "碰壁了！";
        Random random = new Random();
        return penalties[random.nextInt(penalties.length)];
    }

    public String getRedReward() { return redReward; }
    public void setRedReward(String redReward) { this.redReward = redReward; }

    public String getGreenReward() { return greenReward; }
    public void setGreenReward(String greenReward) { this.greenReward = greenReward; }

    public String getBlueReward() { return blueReward; }
    public void setBlueReward(String blueReward) { this.blueReward = blueReward; }

    public String getYellowReward() { return yellowReward; }
    public void setYellowReward(String yellowReward) { this.yellowReward = yellowReward; }

    public String getPurpleReward() { return purpleReward; }
    public void setPurpleReward(String purpleReward) { this.purpleReward = purpleReward; }

    public String getRewardForColor(int color) {
        if (color == Color.parseColor("#FF5252")) return redReward;
        if (color == Color.parseColor("#69F0AE")) return greenReward;
        if (color == Color.parseColor("#448AFF")) return blueReward;
        if (color == Color.parseColor("#FFD740")) return yellowReward;
        if (color == Color.parseColor("#E040FB")) return purpleReward;
        return "获得奖励！";
    }

    public int getTimeLimit() { return timeLimit; }
    public void setTimeLimit(int timeLimit) { this.timeLimit = timeLimit; }

    public int getMapSize() { return mapSize; }
    public void setMapSize(int mapSize) { this.mapSize = mapSize; }

    public int getSnakeSpeed() { return snakeSpeed; }
    public void setSnakeSpeed(int snakeSpeed) { this.snakeSpeed = snakeSpeed; }

    public int getCellSize() { return cellSize; }
    public void setCellSize(int cellSize) { this.cellSize = cellSize; }
}