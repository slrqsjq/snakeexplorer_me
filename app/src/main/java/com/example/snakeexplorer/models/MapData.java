package com.example.snakeexplorer.models;

public class MapData {
    public static final int EMPTY = 0;
    public static final int WALL = 1;
    public static final int GROUND = 2;
    public static final int GRASS = 3;
    public static final int APPLE = 4;

    private int[][] map;
    private int width;
    private int height;

    public MapData(int width, int height) {
        this.width = width;
        this.height = height;
        this.map = new int[height][width];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int[][] getMap() {
        return map;
    }

    public void setCell(int x, int y, int value) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            map[y][x] = value;
        }
    }

    public int getCell(int x, int y) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            return map[y][x];
        }
        return WALL;
    }
}