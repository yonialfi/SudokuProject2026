package com.example.sudokuproject2026;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.app.Activity;
import android.widget.Toast;

public class CustomView extends SurfaceView implements Runnable {
    private Context context;
    private Thread thread;
    private float wScreen, hScreen;
    private SurfaceHolder holder;
    private SudokuGame game;
    private boolean isRunning = true;
    private boolean gameOverShown = false;

    public CustomView(Context context, float wScreen, float hScreen, BoardCration.Difficulty difficulty) {
        super(context);
        this.context = context;
        this.wScreen = wScreen;
        this.hScreen = hScreen;

        game = new SudokuGame(context, wScreen, hScreen, difficulty);
        holder = getHolder();
        thread = new Thread(this);
        thread.start();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float ex = event.getX();
        float ey = event.getY();
        game.touchUpdate(ex, ey, event.getAction());
        return true;
    }

    public void drawSurface() {
        if (holder.getSurface().isValid()) {
            Canvas canvas = holder.lockCanvas();
            canvas.drawColor(Color.parseColor("#1a1a2e"));

            game.draw(canvas);
            holder.unlockCanvasAndPost(canvas);
        }
    }

    @Override
    public void run() {
        while (isRunning) {
            drawSurface();
            game.update();

            if (game.isGameOver() && !gameOverShown) {
                gameOverShown = true;
                ((Activity) context).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(context, "Game Over! You made 3 mistakes.", Toast.LENGTH_LONG).show();
                        ((Activity) context).finish();
                    }
                });
            }

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void stopGame() {
        isRunning = false;
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}