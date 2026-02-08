package com.example.sudokuproject2026;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class GameOptionFragment extends Fragment {

    private TextView dailyStreakNumber;
    private TextView gameTime;
    private TextView gameDifficulty;
    private Button continueGameButton;
    private Button newGameButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_game_option, container, false);

        // Initialize views
        dailyStreakNumber = view.findViewById(R.id.dailyStreakNumber);
        gameTime = view.findViewById(R.id.gameTime);
        gameDifficulty = view.findViewById(R.id.gameDifficulty);
        continueGameButton = view.findViewById(R.id.continueGameButton);
        newGameButton = view.findViewById(R.id.newGameButton);

        // Set click listeners
        continueGameButton.setOnClickListener(v -> continueGame());
        newGameButton.setOnClickListener(v -> showDifficultyDialog());

        // Load saved data (you can implement this later)
        loadGameData();

        return view;
    }

    private void continueGame() {
        // TODO: Continue existing game
        // Navigate to game activity/fragment
    }

    private void showDifficultyDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());

        // Create custom view for dialog
        View dialogView = getLayoutInflater().inflate(R.layout.game_difficulty_options, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Make dialog cancelable when clicking outside
        dialog.setCanceledOnTouchOutside(true);

        // Set up difficulty buttons
        Button easyButton = dialogView.findViewById(R.id.easyButton);
        Button mediumButton = dialogView.findViewById(R.id.mediumButton);
        Button hardButton = dialogView.findViewById(R.id.hardButton);

        easyButton.setOnClickListener(v -> {
            startNewGame(BoardCration.Difficulty.EASY);
            dialog.dismiss();
        });

        mediumButton.setOnClickListener(v -> {
            startNewGame(BoardCration.Difficulty.MEDIUM);
            dialog.dismiss();
        });

        hardButton.setOnClickListener(v -> {
            startNewGame(BoardCration.Difficulty.HARD);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void startNewGame(BoardCration.Difficulty difficulty) {
        Intent intent = new Intent(getActivity(), SudokuGameActivity.class);
        intent.putExtra("difficulty", difficulty.name());
        startActivity(intent);
    }

    private void loadGameData() {
        // TODO: Load saved game data
        // For now, set example values
        dailyStreakNumber.setText("5");
        gameTime.setText("15:32");
        gameDifficulty.setText("Medium");
    }
}