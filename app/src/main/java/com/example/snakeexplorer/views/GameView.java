package com.example.snakeexplorer.views;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.View;
import com.example.snakeexplorer.R;
import com.example.snakeexplorer.models.GameSettings;
import com.example.snakeexplorer.models.MapData;
import com.example.snakeexplorer.models.Position;
import com.example.snakeexplorer.models.Snake;
import com.example.snakeexplorer.utils.MapGenerator;
import com.example.snakeexplorer.utils.PreferencesManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    private static class Apple {
        Position position;
        int color;
        boolean canBeHidden; // 是否可以被草丛遮盖

        Apple(Position position, int color, boolean canBeHidden) {
            this.position = position;
            this.color = color;
            this.canBeHidden = canBeHidden;
        }
    }

    private Snake snake;
    private MapData mapData;

    private Bitmap rawWall, rawGround, rawGrass, rawHead, rawBody, rawApple;
    private Bitmap scaledWall, scaledGround, scaledGrass, scaledHead, scaledBody, scaledApple;

    private int cellSize;
    private int snakeSpeed;

    private int viewWidth;
    private int viewHeight;
    private Handler handler;
    private Runnable gameLoop;
    private boolean isGameRunning;
    private boolean isGamePaused;
    private int score;
    private OnGameEventListener listener;
    private float cameraX;
    private float cameraY;
    private int[] appleColors;
    private Random random;

    private float interpolation = 0f;
    private static final int FRAMES_PER_MOVE = 8;
    private int currentFrame = 0;
    private List<Position> previousSnakeBody;

    private List<List<Position>> snakeHistory;
    private static final int HISTORY_SIZE = 50;

    private List<Apple> apples;
    private static final int TOTAL_APPLES = 2; // 固定2个苹果

    private Paint applePaint;

    // 保存碰壁前的方向
    private int directionBeforeCollision = -1;

    public interface OnGameEventListener {
        void onWallCollision();
        void onAppleEaten(int appleColor);
        void onGameOver();
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        PreferencesManager prefs = new PreferencesManager(context);
        GameSettings settings = prefs.loadSettings();

        this.cellSize = settings.getCellSize();
        this.snakeSpeed = settings.getSnakeSpeed();

        score = 0;
        random = new Random();
        previousSnakeBody = new ArrayList<>();
        snakeHistory = new ArrayList<>();
        apples = new ArrayList<>();

        applePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        applePaint.setStyle(Paint.Style.FILL);

        try {
            rawWall = BitmapFactory.decodeResource(getResources(), R.drawable.wall);
            rawGround = BitmapFactory.decodeResource(getResources(), R.drawable.grand);
            rawGrass = BitmapFactory.decodeResource(getResources(), R.drawable.grass);
            rawHead = BitmapFactory.decodeResource(getResources(), R.drawable.head);
            rawBody = BitmapFactory.decodeResource(getResources(), R.drawable.body);
            rawApple = BitmapFactory.decodeResource(getResources(), R.drawable.apple);

            resizeBitmaps(cellSize);
        } catch (Exception e) {
            e.printStackTrace();
        }

        appleColors = new int[]{
                Color.parseColor("#FF5252"),
                Color.parseColor("#69F0AE"),
                Color.parseColor("#448AFF"),
                Color.parseColor("#FFD740"),
                Color.parseColor("#E040FB")
        };

        handler = new Handler();
        gameLoop = new Runnable() {
            @Override
            public void run() {
                if (isGameRunning && !isGamePaused) {
                    updateSmooth();
                    invalidate();
                    handler.postDelayed(this, snakeSpeed / FRAMES_PER_MOVE);
                }
            }
        };
    }

    private void resizeBitmaps(int size) {
        if (size <= 0) return;
        if (rawWall != null) scaledWall = Bitmap.createScaledBitmap(rawWall, size, size, false);
        if (rawGround != null) scaledGround = Bitmap.createScaledBitmap(rawGround, size, size, false);
        if (rawGrass != null) scaledGrass = Bitmap.createScaledBitmap(rawGrass, size, size, false);
        if (rawHead != null) scaledHead = Bitmap.createScaledBitmap(rawHead, size, size, false);
        if (rawBody != null) scaledBody = Bitmap.createScaledBitmap(rawBody, size, size, false);
        if (rawApple != null) scaledApple = Bitmap.createScaledBitmap(rawApple, size, size, false);
    }

    public void setMapSize(int size) {
        mapData = MapGenerator.generateMap(size, size);
        snake = new Snake(size / 2, size / 2);
        cameraX = 0;
        cameraY = 0;
        snakeHistory.clear();
        apples.clear();

        // 生成2个苹果：1个必定不在草丛，1个随意
        generateNewApple(false); // 不能被草丛遮盖
        generateNewApple(true);  // 可以被草丛遮盖

        saveSnakeState();
        startGame();
    }

    private void startGame() {
        isGameRunning = true;
        isGamePaused = false;
        currentFrame = 0;
        interpolation = 0f;
        copySnakeBody();
        handler.post(gameLoop);
    }

    public void pauseGame() {
        isGamePaused = true;
        handler.removeCallbacks(gameLoop);
        // 保存碰壁时的方向
        directionBeforeCollision = snake.getDirection();
    }

    public void resumeGame() {
        isGamePaused = false;
        currentFrame = 0;
        interpolation = 0f;
        copySnakeBody();

        // 恢复到碰壁前的方向，让蛇停止移动
        if (directionBeforeCollision != -1) {
            snake.setDirection(directionBeforeCollision);
            directionBeforeCollision = -1;
        }

        handler.post(gameLoop);
    }

    public void changeDirection(Direction direction) {
        if (isGamePaused) return;
        switch (direction) {
            case UP: snake.setDirection(Snake.UP); break;
            case DOWN: snake.setDirection(Snake.DOWN); break;
            case LEFT: snake.setDirection(Snake.LEFT); break;
            case RIGHT: snake.setDirection(Snake.RIGHT); break;
        }
    }

    private void updateSmooth() {
        currentFrame++;
        interpolation = currentFrame / (float) FRAMES_PER_MOVE;

        Position head = snake.getHead();
        updateCameraSmooth(head);

        if (currentFrame >= FRAMES_PER_MOVE) {
            currentFrame = 0;
            interpolation = 0f;
            copySnakeBody();

            saveSnakeState();
            snake.move();
            head = snake.getHead();

            int cellType = mapData.getCell(head.getX(), head.getY());

            if (snake.checkSelfCollision()) {
                pauseGame();
                if (listener != null) listener.onGameOver();
                return;
            }

            if (cellType == MapData.WALL) {
                pauseGame();
                rollbackSnake(2);
                if (listener != null) listener.onWallCollision();
                return;
            }

            for (int i = apples.size() - 1; i >= 0; i--) {
                Apple apple = apples.get(i);
                if (head.equals(apple.position)) {
                    snake.grow();
                    score += 10;
                    if (listener != null) listener.onAppleEaten(apple.color);

                    // 移除被吃掉的苹果，生成新的，保持相同属性
                    boolean wasHideable = apple.canBeHidden;
                    apples.remove(i);
                    generateNewApple(wasHideable);
                    break;
                }
            }
        }
    }

    private void saveSnakeState() {
        List<Position> currentState = new ArrayList<>();
        for (Position pos : snake.getBody()) {
            currentState.add(new Position(pos.getX(), pos.getY()));
        }
        snakeHistory.add(0, currentState);

        if (snakeHistory.size() > HISTORY_SIZE) {
            snakeHistory.remove(snakeHistory.size() - 1);
        }
    }

    private void rollbackSnake(int steps) {
        if (snakeHistory.size() > steps) {
            List<Position> previousState = snakeHistory.get(steps);
            snake.getBody().clear();
            for (Position pos : previousState) {
                snake.getBody().add(new Position(pos.getX(), pos.getY()));
            }
            copySnakeBody();
        }
    }

    private void copySnakeBody() {
        previousSnakeBody.clear();
        for (Position pos : snake.getBody()) {
            previousSnakeBody.add(new Position(pos.getX(), pos.getY()));
        }
    }

    private void updateCameraSmooth(Position head) {
        if (viewWidth > 0 && viewHeight > 0) {
            int visibleCols = viewWidth / cellSize;
            int visibleRows = viewHeight / cellSize;

            float currentHeadX = previousSnakeBody.isEmpty() ? head.getX() :
                    previousSnakeBody.get(0).getX() + (head.getX() - previousSnakeBody.get(0).getX()) * interpolation;
            float currentHeadY = previousSnakeBody.isEmpty() ? head.getY() :
                    previousSnakeBody.get(0).getY() + (head.getY() - previousSnakeBody.get(0).getY()) * interpolation;

            float targetX = currentHeadX - visibleCols / 2f;
            float targetY = currentHeadY - visibleRows / 2f;

            cameraX += (targetX - cameraX) * 0.2f;
            cameraY += (targetY - cameraY) * 0.2f;

            cameraX = Math.max(0, Math.min(cameraX, mapData.getWidth() - visibleCols));
            cameraY = Math.max(0, Math.min(cameraY, mapData.getHeight() - visibleRows));
        }
    }

    private void generateNewApple(boolean canBeHidden) {
        Position newPos;
        int maxTries = 100;
        do {
            int x = random.nextInt(mapData.getWidth());
            int y = random.nextInt(mapData.getHeight());
            newPos = new Position(x, y);

            // 如果不能被隐藏，确保不在草丛上
            if (!canBeHidden && mapData.getCell(x, y) == MapData.GRASS) {
                continue;
            }

            maxTries--;
        } while ((mapData.getCell(newPos.getX(), newPos.getY()) == MapData.WALL
                || isSnakeAt(newPos)
                || isAppleAt(newPos)) && maxTries > 0);

        int color = appleColors[random.nextInt(appleColors.length)];
        apples.add(new Apple(newPos, color, canBeHidden));
    }

    private boolean isSnakeAt(Position pos) {
        for (Position bodyPart : snake.getBody()) {
            if (bodyPart.equals(pos)) return true;
        }
        return false;
    }

    private boolean isAppleAt(Position pos) {
        for (Apple apple : apples) {
            if (apple.position.equals(pos)) return true;
        }
        return false;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        viewWidth = w;
        viewHeight = h;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mapData == null || scaledGround == null) return;

        int visibleCols = (int) Math.ceil(viewWidth / (float) cellSize) + 2;
        int visibleRows = (int) Math.ceil(viewHeight / (float) cellSize) + 2;

        int startX = Math.max(0, (int) cameraX - 1);
        int startY = Math.max(0, (int) cameraY - 1);
        int endX = Math.min(startX + visibleCols + 2, mapData.getWidth());
        int endY = Math.min(startY + visibleRows + 2, mapData.getHeight());

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {
                float drawX = (x - cameraX) * cellSize;
                float drawY = (y - cameraY) * cellSize;

                canvas.drawBitmap(scaledGround, drawX, drawY, null);

                int cellType = mapData.getCell(x, y);
                if (cellType == MapData.WALL) {
                    canvas.drawBitmap(scaledWall, drawX, drawY, null);
                }
            }
        }

        // 绘制所有苹果
        for (Apple apple : apples) {
            float appleX = (apple.position.getX() - cameraX) * cellSize;
            float appleY = (apple.position.getY() - cameraY) * cellSize;

            if (appleX > -cellSize && appleX < viewWidth && appleY > -cellSize && appleY < viewHeight) {
                canvas.drawBitmap(scaledApple, appleX, appleY, null);

                applePaint.setColor(apple.color);
                applePaint.setAlpha(180);
                canvas.drawCircle(appleX + cellSize / 2f, appleY + cellSize / 2f,
                        cellSize / 3f, applePaint);
            }
        }

        drawSmoothSnake(canvas);

        // 绘制草丛（会遮盖可被隐藏的苹果）
        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {
                if (mapData.getCell(x, y) == MapData.GRASS) {
                    float drawX = (x - cameraX) * cellSize;
                    float drawY = (y - cameraY) * cellSize;
                    canvas.drawBitmap(scaledGrass, drawX, drawY, null);
                }
            }
        }
    }

    private void drawSmoothSnake(Canvas canvas) {
        List<Position> currentBody = snake.getBody();

        for (int i = 0; i < currentBody.size(); i++) {
            Position currentPos = currentBody.get(i);
            Position previousPos = i < previousSnakeBody.size() ?
                    previousSnakeBody.get(i) : currentPos;

            float smoothX = previousPos.getX() + (currentPos.getX() - previousPos.getX()) * interpolation;
            float smoothY = previousPos.getY() + (currentPos.getY() - previousPos.getY()) * interpolation;

            float drawX = (smoothX - cameraX) * cellSize;
            float drawY = (smoothY - cameraY) * cellSize;

            if (drawX > -cellSize && drawX < viewWidth && drawY > -cellSize && drawY < viewHeight) {
                if (i == 0) {
                    canvas.drawBitmap(scaledHead, drawX, drawY, null);
                } else {
                    canvas.drawBitmap(scaledBody, drawX, drawY, null);
                }
            }
        }
    }

    public void setOnGameEventListener(OnGameEventListener listener) {
        this.listener = listener;
    }

    public int getScore() {
        return score;
    }
}