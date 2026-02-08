package com.example.sudokuproject2026;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;

public class SudokuGame {
    private float wScreen, hScreen;
    private Context context;
    private BoardCration boardCreation;

    private float boardSize;
    private float cellSize;
    private float boardX, boardY;

    private int selectedRow = -1;
    private int selectedCol = -1;

    private NumberButton[] numberButtons;
    private float buttonY;
    private float buttonSize;

    private long startTime;
    private int elapsedSeconds = 0;

    private Paint gridPaint;
    private Paint thickGridPaint;
    private Paint selectedPaint;
    private Paint textPaint;
    private Paint numberPaint;
    private Paint errorPaint;
    private Paint initialNumberPaint;

    public SudokuGame(Context context, float wScreen, float hScreen, BoardCration.Difficulty difficulty) {
        this.wScreen = wScreen;
        this.hScreen = hScreen;
        this.context = context;

        boardCreation = new BoardCration();
        boardCreation.generatePuzzle(difficulty);

        float padding = wScreen * 0.05f;
        boardSize = wScreen - (padding * 2);
        cellSize = boardSize / 9;
        boardX = padding;
        boardY = hScreen * 0.15f;

        buttonSize = wScreen / 10;
        buttonY = boardY + boardSize + 50;
        setupNumberButtons();

        setupPaints();

        startTime = System.currentTimeMillis();
    }

    private void setupPaints() {
        gridPaint = new Paint();
        gridPaint.setColor(Color.parseColor("#444466"));
        gridPaint.setStrokeWidth(2);
        gridPaint.setStyle(Paint.Style.STROKE);

        thickGridPaint = new Paint();
        thickGridPaint.setColor(Color.parseColor("#666688"));
        thickGridPaint.setStrokeWidth(6);
        thickGridPaint.setStyle(Paint.Style.STROKE);

        selectedPaint = new Paint();
        selectedPaint.setColor(Color.parseColor("#4a90e2"));
        selectedPaint.setAlpha(100);
        selectedPaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(40);
        textPaint.setTextAlign(Paint.Align.CENTER);

        numberPaint = new Paint();
        numberPaint.setColor(Color.parseColor("#4a90e2"));
        numberPaint.setTextSize(cellSize * 0.6f);
        numberPaint.setTextAlign(Paint.Align.CENTER);
        numberPaint.setAntiAlias(true);

        initialNumberPaint = new Paint();
        initialNumberPaint.setColor(Color.WHITE);
        initialNumberPaint.setTextSize(cellSize * 0.6f);
        initialNumberPaint.setTextAlign(Paint.Align.CENTER);
        initialNumberPaint.setAntiAlias(true);
        initialNumberPaint.setFakeBoldText(true);

        errorPaint = new Paint();
        errorPaint.setColor(Color.parseColor("#d9534f"));
        errorPaint.setTextSize(cellSize * 0.6f);
        errorPaint.setTextAlign(Paint.Align.CENTER);
        errorPaint.setAntiAlias(true);
    }

    private void setupNumberButtons() {
        numberButtons = new NumberButton[9];
        float spacing = (wScreen - (buttonSize * 9)) / 10;

        for (int i = 0; i < 9; i++) {
            float x = spacing + (buttonSize + spacing) * i;
            numberButtons[i] = new NumberButton(i + 1, x, buttonY, buttonSize);
        }
    }

    public void draw(Canvas canvas) {
        drawTimer(canvas);

        Paint boardBg = new Paint();
        boardBg.setColor(Color.parseColor("#16213e"));
        boardBg.setStyle(Paint.Style.FILL);
        canvas.drawRect(boardX, boardY, boardX + boardSize, boardY + boardSize, boardBg);

        if (selectedRow >= 0 && selectedCol >= 0) {
            float x = boardX + selectedCol * cellSize;
            float y = boardY + selectedRow * cellSize;
            canvas.drawRect(x, y, x + cellSize, y + cellSize, selectedPaint);
        }

        for (int i = 0; i <= 9; i++) {
            float offset = i * cellSize;
            Paint paint = (i % 3 == 0) ? thickGridPaint : gridPaint;

            canvas.drawLine(boardX + offset, boardY,
                    boardX + offset, boardY + boardSize, paint);

            canvas.drawLine(boardX, boardY + offset,
                    boardX + boardSize, boardY + offset, paint);
        }

        drawNumbers(canvas);

        for (NumberButton btn : numberButtons) {
            btn.draw(canvas);
        }

        drawMistakes(canvas);
    }

    private void drawTimer(Canvas canvas) {
        String time = formatTime(elapsedSeconds);
        Paint timerPaint = new Paint();
        timerPaint.setColor(Color.WHITE);
        timerPaint.setTextSize(60);
        timerPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("⏱ " + time, wScreen / 2, 80, timerPaint);
    }

    private String formatTime(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    private void drawNumbers(Canvas canvas) {
        int[][] board = boardCreation.getBoard();
        int[][] playerBoard = boardCreation.getPlayerBoard();

        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                float x = boardX + j * cellSize + cellSize / 2;
                float y = boardY + i * cellSize + cellSize / 2 + cellSize * 0.2f;

                if (board[i][j] != 0) {
                    canvas.drawText(String.valueOf(board[i][j]), x, y, initialNumberPaint);
                } else if (playerBoard[i][j] != 0) {
                    Paint paint = boardCreation.isCellCorrect(i, j) ? numberPaint : errorPaint;
                    canvas.drawText(String.valueOf(playerBoard[i][j]), x, y, paint);
                }
            }
        }
    }

    private void drawMistakes(Canvas canvas) {
        int mistakes = boardCreation.countMistakes();
        Paint mistakePaint = new Paint();
        mistakePaint.setColor(Color.parseColor("#d9534f"));
        mistakePaint.setTextSize(40);
        mistakePaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText("❌ Mistakes: " + mistakes, 40, hScreen - 50, mistakePaint);
    }

    public void touchUpdate(float ex, float ey, int action) {
        if (action == MotionEvent.ACTION_DOWN) {
            if (ex >= boardX && ex <= boardX + boardSize &&
                    ey >= boardY && ey <= boardY + boardSize) {

                selectedCol = (int)((ex - boardX) / cellSize);
                selectedRow = (int)((ey - boardY) / cellSize);

                if (boardCreation.getBoard()[selectedRow][selectedCol] != 0) {
                    selectedRow = -1;
                    selectedCol = -1;
                }
            }
            else {
                for (NumberButton btn : numberButtons) {
                    if (btn.contains(ex, ey)) {
                        if (selectedRow >= 0 && selectedCol >= 0) {
                            boardCreation.makeMove(selectedRow, selectedCol, btn.getNumber());

                            if (boardCreation.isGameOver()) {
                                return;
                            }

                            if (boardCreation.isPuzzleComplete()) {
                                if (boardCreation.isPuzzleCorrect()) {
                                    // TODO: Show win screen
                                }
                            }
                        }
                        break;
                    }
                }
            }
        }
    }

    public void update() {
        long currentTime = System.currentTimeMillis();
        elapsedSeconds = (int)((currentTime - startTime) / 1000);
    }

    public boolean isGameOver() {
        return boardCreation.isGameOver();
    }

    private class NumberButton {
        private int number;
        private float x, y, size;
        private Paint paint;
        private Paint textPaint;

        public NumberButton(int number, float x, float y, float size) {
            this.number = number;
            this.x = x;
            this.y = y;
            this.size = size;

            paint = new Paint();
            paint.setColor(Color.parseColor("#4a90e2"));
            paint.setStyle(Paint.Style.FILL);

            textPaint = new Paint();
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(size * 0.5f);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setAntiAlias(true);
        }

        public void draw(Canvas canvas) {
            canvas.drawRect(x, y, x + size, y + size, paint);
            canvas.drawText(String.valueOf(number),
                    x + size / 2,
                    y + size / 2 + size * 0.15f,
                    textPaint);
        }

        public boolean contains(float px, float py) {
            return px >= x && px <= x + size && py >= y && py <= y + size;
        }

        public int getNumber() {
            return number;
        }
    }
}