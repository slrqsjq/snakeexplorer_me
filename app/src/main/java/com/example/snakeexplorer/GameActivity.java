package com.example.snakeexplorer;

import android.app.Dialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.snakeexplorer.models.GameSettings;
import com.example.snakeexplorer.utils.PreferencesManager;
import com.example.snakeexplorer.views.GameView;
import com.google.android.material.button.MaterialButton;

public class GameActivity extends AppCompatActivity {

    private GameView gameView;
    private TextView tvTimer;
    private TextView tvScore;
    private CountDownTimer gameTimer;
    private PreferencesManager preferencesManager;
    private GameSettings gameSettings;
    private int timeLeft;
    private Dialog countdownDialog;
    private boolean isTimerPaused = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        preferencesManager = new PreferencesManager(this);
        gameSettings = preferencesManager.loadSettings();

        gameView = findViewById(R.id.gameView);
        tvTimer = findViewById(R.id.tvTimer);
        tvScore = findViewById(R.id.tvScore);

        MaterialButton btnUp = findViewById(R.id.btnUp);
        MaterialButton btnDown = findViewById(R.id.btnDown);
        MaterialButton btnLeft = findViewById(R.id.btnLeft);
        MaterialButton btnRight = findViewById(R.id.btnRight);
        MaterialButton btnPause = findViewById(R.id.btnPause);

        btnUp.setOnClickListener(v -> gameView.changeDirection(GameView.Direction.UP));
        btnDown.setOnClickListener(v -> gameView.changeDirection(GameView.Direction.DOWN));
        btnLeft.setOnClickListener(v -> gameView.changeDirection(GameView.Direction.LEFT));
        btnRight.setOnClickListener(v -> gameView.changeDirection(GameView.Direction.RIGHT));

        btnPause.setOnClickListener(v -> showPauseDialog());

        gameView.setOnGameEventListener(new GameView.OnGameEventListener() {
            @Override
            public void onWallCollision() {
                pauseTimer();
                showPenaltyDialog();
            }

            @Override
            public void onAppleEaten(int appleColor) {
                updateScore();
                resetTimer();
                pauseTimer();
                showRewardDialog(appleColor);
            }

            @Override
            public void onGameOver() {
                if (gameTimer != null) gameTimer.cancel();
                showGameOverDialog("你咬到了自己！");
            }
        });

        gameView.setMapSize(gameSettings.getMapSize());
        updateScore();
        startTimer();
    }

    private void startTimer() {
        timeLeft = gameSettings.getTimeLimit();
        updateTimerDisplay();
        isTimerPaused = false;

        gameTimer = new CountDownTimer(timeLeft * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (!isTimerPaused) {
                    timeLeft = (int) (millisUntilFinished / 1000);
                    updateTimerDisplay();
                }
            }
            @Override
            public void onFinish() {
                if (!isTimerPaused) {
                    gameView.pauseGame();
                    showTimeUpDialog();
                }
            }
        }.start();
    }

    private void pauseTimer() {
        isTimerPaused = true;
    }

    private void resumeTimer() {
        isTimerPaused = false;
    }

    private void resetTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }
        startTimer();
    }

    private void updateTimerDisplay() {
        int minutes = timeLeft / 60;
        int seconds = timeLeft % 60;
        tvTimer.setText(String.format("时间: %02d:%02d", minutes, seconds));
    }

    private void updateScore() {
        tvScore.setText(String.format("得分: %d", gameView.getScore()));
    }

    private void showPenaltyDialog() {
        gameView.pauseGame();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_penalty);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView tvPenaltyContent = dialog.findViewById(R.id.tvPenaltyContent);
        MaterialButton btnConfirmPenalty = dialog.findViewById(R.id.btnConfirmPenalty);

        tvPenaltyContent.setText(gameSettings.getRandomPenalty());

        btnConfirmPenalty.setOnClickListener(v -> {
            dialog.dismiss();
            startResumeCountdown();
        });
        dialog.show();
    }

    private void startResumeCountdown() {
        countdownDialog = new Dialog(this);
        countdownDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        countdownDialog.setContentView(R.layout.dialog_countdown);
        countdownDialog.setCancelable(false);

        // 设置对话框窗口背景为透明
        Window window = countdownDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            // 设置对话框整体透明度（70%透明）
            WindowManager.LayoutParams params = window.getAttributes();
            params.alpha = 0.85f; // 0.0完全透明，1.0完全不透明
            window.setAttributes(params);
        }

        TextView tvCountdown = countdownDialog.findViewById(R.id.tvCountdown);
        countdownDialog.show();

        new CountDownTimer(3200, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) Math.ceil(millisUntilFinished / 1000.0);
                if (seconds > 0) {
                    tvCountdown.setText(String.valueOf(seconds));
                }
            }
            @Override
            public void onFinish() {
                if (countdownDialog.isShowing()) countdownDialog.dismiss();
                gameView.resumeGame();
                resumeTimer();
            }
        }.start();
    }

    private void showRewardDialog(int appleColor) {
        gameView.pauseGame();
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_reward);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView tvRewardContent = dialog.findViewById(R.id.tvRewardContent);
        MaterialButton btnConfirmReward = dialog.findViewById(R.id.btnConfirmReward);

        tvRewardContent.setText(gameSettings.getRewardForColor(appleColor));
        btnConfirmReward.setOnClickListener(v -> {
            dialog.dismiss();
            gameView.resumeGame();
            resumeTimer();
        });
        dialog.show();
    }

    private void showPauseDialog() {
        gameView.pauseGame();
        pauseTimer();

        new AlertDialog.Builder(this)
                .setTitle("游戏暂停")
                .setMessage("选择操作")
                .setCancelable(false)
                .setPositiveButton("继续游戏", (d, w) -> {
                    gameView.resumeGame();
                    resumeTimer();
                })
                .setNegativeButton("退出游戏", (d, w) -> finish())
                .show();
    }

    private void showTimeUpDialog() {
        new AlertDialog.Builder(this)
                .setTitle("时间到！")
                .setMessage("游戏结束\n最终得分: " + gameView.getScore())
                .setCancelable(false)
                .setPositiveButton("返回主菜单", (d, w) -> finish())
                .show();
    }

    private void showGameOverDialog(String reason) {
        new AlertDialog.Builder(this)
                .setTitle("游戏结束")
                .setMessage(reason + "\n最终得分: " + gameView.getScore())
                .setCancelable(false)
                .setPositiveButton("返回主菜单", (d, w) -> finish())
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gameView != null) gameView.pauseGame();
        pauseTimer();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gameTimer != null) gameTimer.cancel();
    }
}