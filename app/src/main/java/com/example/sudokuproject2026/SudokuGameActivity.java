package com.example.sudokuproject2026;

import android.os.Bundle;
import android.widget.FrameLayout;
import androidx.appcompat.app.AppCompatActivity;

public class SudokuGameActivity extends AppCompatActivity {
    private FrameLayout frmMain;
    private CustomView cv;
    private BoardCration.Difficulty difficulty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sudoku_game);

        frmMain = findViewById(R.id.frmMain);

        String difficultyStr = getIntent().getStringExtra("difficulty");
        if (difficultyStr != null) {
            difficulty = BoardCration.Difficulty.valueOf(difficultyStr);
        } else {
            difficulty = BoardCration.Difficulty.EASY;
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (cv == null && hasFocus) {
            cv = new CustomView(this, frmMain.getWidth(), frmMain.getHeight(), difficulty);
            frmMain.addView(cv);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cv != null) {
            cv.stopGame();
        }
    }
}