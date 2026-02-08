package com.example.sudokuproject2026;

import java.util.Random;
public class BoardCration {

    private static final int SIZE = 9;
    private static final int SUBGRID = 3;

    // Difficulty levels - number of cells to remove
    public enum Difficulty {
        EASY(30),      // Remove 30 cells
        MEDIUM(40),    // Remove 40 cells
        HARD(50);      // Remove 50 cells

        private final int cellsToRemove;

        Difficulty(int cellsToRemove) {
            this.cellsToRemove = cellsToRemove;
        }

        public int getCellsToRemove() {
            return cellsToRemove;
        }
    }

    private int[][] board;          // The initial puzzle (with some numbers filled)
    private int[][] solution;       // The complete solution (hidden from player)
    private int[][] playerBoard;    // Only the numbers the player added (0 for initial cells)
    private Random random;
    private int mistakeCount = 0;  // Cumulative mistake counter
    private boolean gameOver = false;  // Game over flag
    public BoardCration() {
        board = new int[SIZE][SIZE];
        solution = new int[SIZE][SIZE];
        playerBoard = new int[SIZE][SIZE];
        random = new Random();
    }

    // Generate a complete Sudoku puzzle
    public int[][] generatePuzzle(Difficulty difficulty) {
        // Step 1: Create a complete valid Sudoku
        fillDiagonal();
        fillRemaining(0, SUBGRID);

        // Step 2: Save the solution
        copySolution();

        // Step 3: Remove cells based on difficulty
        removeCells(difficulty.getCellsToRemove());

        // Step 4: Initialize playerBoard to all zeros
        initializePlayerBoard();

        return board;
    }

    // Get the solution (hidden - for debugging only)
    public int[][] getSolution() {
        return solution;
    }

    // Get the initial puzzle (what player sees at start)
    public int[][] getBoard() {
        return board;
    }

    // Get only the numbers the player added
    public int[][] getPlayerBoard() {
        return playerBoard;
    }

    // Get the combined view (initial + player numbers)
    public int[][] getCombinedBoard() {
        int[][] combined = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (board[i][j] != 0) {
                    combined[i][j] = board[i][j];  // Initial number
                } else {
                    combined[i][j] = playerBoard[i][j];  // Player's number
                }
            }
        }
        return combined;
    }

    // Initialize player board to all zeros
    private void initializePlayerBoard() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                playerBoard[i][j] = 0;
            }
        }
    }

    // Fill diagonal 3x3 boxes
    private void fillDiagonal() {
        for (int i = 0; i < SIZE; i += SUBGRID) {
            fillBox(i, i);
        }
    }

    // Fill a 3x3 box
    private void fillBox(int row, int col) {
        int num;
        for (int i = 0; i < SUBGRID; i++) {
            for (int j = 0; j < SUBGRID; j++) {
                do {
                    num = random.nextInt(SIZE) + 1;
                } while (!isValidInBox(row, col, num));

                board[row + i][col + j] = num;
            }
        }
    }

    // Check if number is valid in box
    private boolean isValidInBox(int rowStart, int colStart, int num) {
        for (int i = 0; i < SUBGRID; i++) {
            for (int j = 0; j < SUBGRID; j++) {
                if (board[rowStart + i][colStart + j] == num) {
                    return false;
                }
            }
        }
        return true;
    }

    // Fill remaining cells using backtracking
    private boolean fillRemaining(int i, int j) {
        if (j >= SIZE && i < SIZE - 1) {
            i++;
            j = 0;
        }
        if (i >= SIZE && j >= SIZE) {
            return true;
        }

        if (i < SUBGRID) {
            if (j < SUBGRID) {
                j = SUBGRID;
            }
        } else if (i < SIZE - SUBGRID) {
            if (j == (i / SUBGRID) * SUBGRID) {
                j += SUBGRID;
            }
        } else {
            if (j == SIZE - SUBGRID) {
                i++;
                j = 0;
                if (i >= SIZE) {
                    return true;
                }
            }
        }

        for (int num = 1; num <= SIZE; num++) {
            if (isValid(i, j, num)) {
                board[i][j] = num;
                if (fillRemaining(i, j + 1)) {
                    return true;
                }
                board[i][j] = 0;
            }
        }
        return false;
    }

    // Check if number is valid at position
    private boolean isValid(int row, int col, int num) {
        // Check row
        for (int j = 0; j < SIZE; j++) {
            if (board[row][j] == num) {
                return false;
            }
        }

        // Check column
        for (int i = 0; i < SIZE; i++) {
            if (board[i][col] == num) {
                return false;
            }
        }

        // Check 3x3 box
        int boxRowStart = row - row % SUBGRID;
        int boxColStart = col - col % SUBGRID;
        for (int i = boxRowStart; i < boxRowStart + SUBGRID; i++) {
            for (int j = boxColStart; j < boxColStart + SUBGRID; j++) {
                if (board[i][j] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    // Copy board to solution
    private void copySolution() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                solution[i][j] = board[i][j];
            }
        }
    }

    // Remove cells to create puzzle
    private void removeCells(int count) {
        int removed = 0;
        while (removed < count) {
            int row = random.nextInt(SIZE);
            int col = random.nextInt(SIZE);

            if (board[row][col] != 0) {
                board[row][col] = 0;
                removed++;
            }
        }
    }

    // Player makes a move
    public boolean makeMove(int row, int col, int num) {
        if (gameOver) {
            return false;
        }

        if (board[row][col] != 0) {
            return false;
        }

        if (solution[row][col] != num) {
            mistakeCount++;
            if (mistakeCount >= 3) {
                gameOver = true;
            }
        }

        playerBoard[row][col] = num;
        return true;
    }

    // Clear a cell (player removes a number they added)
    public boolean clearCell(int row, int col) {
        // Check if cell is editable
        if (board[row][col] != 0) {
            return false; // Cannot clear pre-filled cells
        }

        playerBoard[row][col] = 0;
        return true;
    }

    // Check if a specific cell is correct (compare with solution)
    public boolean isCellCorrect(int row, int col) {
        int currentValue;
        if (board[row][col] != 0) {
            currentValue = board[row][col];  // Initial number
        } else {
            currentValue = playerBoard[row][col];  // Player's number
        }
        return currentValue == solution[row][col];
    }

    // Validate if a move is correct (without placing it)
    public boolean validateMove(int row, int col, int num) {
        return solution[row][col] == num;
    }

    // Check if puzzle is complete (all 81 cells filled)
    public boolean isPuzzleComplete() {
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                // Cell must have either initial number or player number
                if (board[i][j] == 0 && playerBoard[i][j] == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    // Check if the completed puzzle is correct (compare with solution)
    public boolean isPuzzleCorrect() {
        if (!isPuzzleComplete()) {
            return false;
        }

        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (!isCellCorrect(i, j)) {
                    return false;
                }
            }
        }
        return true;
    }

    // Count filled cells (initial + player)
    public int countFilledCells() {
        int count = 0;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (board[i][j] != 0 || playerBoard[i][j] != 0) {
                    count++;
                }
            }
        }
        return count;
    }

    // Count only cells filled by player
    public int countPlayerMoves() {
        int count = 0;
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (playerBoard[i][j] != 0) {
                    count++;
                }
            }
        }
        return count;
    }

    // Count mistakes (cells that don't match solution)
    public int countMistakes() {
        return mistakeCount;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getRemainingAttempts() {
        return Math.max(0, 3 - mistakeCount);
    }

    // Print board (for testing)
    public void printBoard() {
        for (int i = 0; i < SIZE; i++) {
            if (i % 3 == 0 && i != 0) {
                System.out.println("------+-------+------");
            }
            for (int j = 0; j < SIZE; j++) {
                if (j % 3 == 0 && j != 0) {
                    System.out.print("| ");
                }
                System.out.print(board[i][j] == 0 ? ". " : board[i][j] + " ");
            }
            System.out.println();
        }
    }
}

// Example usage:
/*
SudokuGenerator generator = new SudokuGenerator();

// Generate easy puzzle
int[][] initialPuzzle = generator.generatePuzzle(SudokuGenerator.Difficulty.EASY);

// What player sees at start (initial numbers)
int[][] board = generator.getBoard();
// Example: board[0][0] = 5 (initial number, cannot edit)
//          board[0][1] = 0 (empty, can edit)

// Only numbers player added (all 0 at start)
int[][] playerMoves = generator.getPlayerBoard();

// Get combined view (what to display on screen)
int[][] displayBoard = generator.getCombinedBoard();

// Player makes a move
boolean success = generator.makeMove(0, 1, 3);  // Put 3 in empty cell
if (success) {
    System.out.println("Move added!");
    // Now playerBoard[0][1] = 3
}

// Try to edit initial cell - will fail
boolean failed = generator.makeMove(0, 0, 7);  // board[0][0] was 5
// failed == false, cannot edit initial numbers

// Clear a cell player filled
generator.clearCell(0, 1);  // Remove the 3 we added
// Now playerBoard[0][1] = 0 again

// Check if specific cell is correct
boolean correct = generator.isCellCorrect(0, 1);

// Count only player's moves
int playerMoves = generator.countPlayerMoves();  // e.g., 10 moves

// Count all filled cells (initial + player)
int totalFilled = generator.countFilledCells();  // e.g., 50 out of 81

// Count mistakes
int mistakes = generator.countMistakes();  // Only counts wrong player moves

// Check if puzzle is complete
if (generator.isPuzzleComplete()) {
    if (generator.isPuzzleCorrect()) {
        System.out.println("You won! 🎉");
    } else {
        System.out.println("Complete but has mistakes");
    }
}

// Key difference:
// - board: initial numbers (fixed, player cannot change)
// - playerBoard: only player's additions (all start as 0)
// - solution: hidden, used only for validation
*/