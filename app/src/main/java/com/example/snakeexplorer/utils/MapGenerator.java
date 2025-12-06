package com.example.snakeexplorer.utils;

import com.example.snakeexplorer.models.MapData;
import java.util.Random;

public class MapGenerator {

    public static MapData generateMap(int width, int height) {
        MapData mapData = new MapData(width, height);
        Random random = new Random();

        // 1. 先把全图填为地面
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                mapData.setCell(x, y, MapData.GROUND);
            }
        }

        // 2. 生成四周的围墙
        for (int x = 0; x < width; x++) {
            mapData.setCell(x, 0, MapData.WALL);
            mapData.setCell(x, height - 1, MapData.WALL);
        }
        for (int y = 0; y < height; y++) {
            mapData.setCell(0, y, MapData.WALL);
            mapData.setCell(width - 1, y, MapData.WALL);
        }

        // 3. 生成随机障碍物 - 墙壁密度 10%
        int totalInnerCells = (width - 2) * (height - 2);
        int wallCount = (int) (totalInnerCells * 0.10);

        for (int i = 0; i < wallCount; i++) {
            int x = random.nextInt(width - 2) + 1;
            int y = random.nextInt(height - 2) + 1;

            // 留出中间区域给蛇出生
            if (Math.abs(x - width/2) < 3 && Math.abs(y - height/2) < 3) {
                continue;
            }

            mapData.setCell(x, y, MapData.WALL);
        }

        // 4. 添加草丛 - 密度 5%
        int grassCount = (int) (totalInnerCells * 0.05);
        for (int i = 0; i < grassCount; i++) {
            int x = random.nextInt(width - 2) + 1;
            int y = random.nextInt(height - 2) + 1;
            if (mapData.getCell(x, y) == MapData.GROUND) {
                mapData.setCell(x, y, MapData.GRASS);
            }
        }

        // 苹果现在由 GameView 管理，不再在这里生成

        return mapData;
    }
}