package com.openclaw.sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SudokuGame {

    private static final int BOARD_SIZE = 9;
    private static final int BOX_SIZE = 3;
    public static final int DIFFICULTY_EASY = 0;
    public static final int DIFFICULTY_NORMAL = 1;
    public static final int DIFFICULTY_HARD = 2;
    private static final int EMPTY_CELLS_FOR_EASY = 30;
    private static final int EMPTY_CELLS_FOR_NORMAL = 40;
    private static final int EMPTY_CELLS_FOR_HARD = 50;

    private final int[][] grid = new int[BOARD_SIZE][BOARD_SIZE];
    private final int[][] solution = new int[BOARD_SIZE][BOARD_SIZE];
    private final int[][] initialGrid = new int[BOARD_SIZE][BOARD_SIZE];
    private final boolean[][] isFixed = new boolean[BOARD_SIZE][BOARD_SIZE];
    private final Random random = new Random();
    private int difficulty = DIFFICULTY_NORMAL;

    public SudokuGame() {
        generatePuzzle();
    }

    public void generatePuzzle() {
        generateSolution();

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                grid[row][col] = solution[row][col];
            }
        }

        int removed = 0;
        int emptyCells = getEmptyCellsForDifficulty();
        while (removed < emptyCells) {
            int row = random.nextInt(BOARD_SIZE);
            int col = random.nextInt(BOARD_SIZE);
            if (grid[row][col] == 0) {
                continue;
            }

            int saved = grid[row][col];
            grid[row][col] = 0;
            if (hasUniqueSolution()) {
                removed++;
            } else {
                grid[row][col] = saved;
            }
        }

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                initialGrid[row][col] = grid[row][col];
                isFixed[row][col] = grid[row][col] != 0;
            }
        }
    }

    public void setDifficulty(int difficulty) {
        if (difficulty < DIFFICULTY_EASY || difficulty > DIFFICULTY_HARD) {
            return;
        }
        this.difficulty = difficulty;
    }

    public int getDifficultyLevel() {
        return difficulty;
    }

    public boolean setNumber(int row, int col, int num) {
        if (!isInsideBoard(row, col) || num < 1 || num > BOARD_SIZE || isFixed[row][col]) {
            return false;
        }

        if (isValidPlacement(grid, row, col, num)) {
            grid[row][col] = num;
            return true;
        }
        return false;
    }

    public void clearCell(int row, int col) {
        if (isInsideBoard(row, col) && !isFixed[row][col]) {
            grid[row][col] = 0;
        }
    }

    public boolean isFixedCell(int row, int col) {
        return isInsideBoard(row, col) && isFixed[row][col];
    }

    public boolean isCorrectValue(int row, int col, int num) {
        return isInsideBoard(row, col) && solution[row][col] == num;
    }

    public boolean checkComplete() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (grid[row][col] == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean checkCorrect() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (grid[row][col] != solution[row][col]) {
                    return false;
                }
            }
        }
        return true;
    }

    public void solve() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            System.arraycopy(solution[row], 0, grid[row], 0, BOARD_SIZE);
        }
    }

    public void reset() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            System.arraycopy(initialGrid[row], 0, grid[row], 0, BOARD_SIZE);
        }
    }

    public int[][] getGrid() {
        int[][] copy = new int[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            System.arraycopy(grid[row], 0, copy[row], 0, BOARD_SIZE);
        }
        return copy;
    }

    public String getDifficulty() {
        if (difficulty == DIFFICULTY_EASY) {
            return "\u7B80\u5355";
        }
        if (difficulty == DIFFICULTY_NORMAL) {
            return "\u4E00\u822C";
        }
        return "\u56F0\u96BE";
    }

    private int getEmptyCellsForDifficulty() {
        if (difficulty == DIFFICULTY_EASY) {
            return EMPTY_CELLS_FOR_EASY;
        }
        if (difficulty == DIFFICULTY_HARD) {
            return EMPTY_CELLS_FOR_HARD;
        }
        return EMPTY_CELLS_FOR_NORMAL;
    }

    private void generateSolution() {
        clearBoards();
        solveSolutionBoard(0, 0);
    }

    private boolean solveSolutionBoard(int row, int col) {
        if (row == BOARD_SIZE) {
            return true;
        }

        int nextRow = col == BOARD_SIZE - 1 ? row + 1 : row;
        int nextCol = (col + 1) % BOARD_SIZE;

        if (solution[row][col] != 0) {
            return solveSolutionBoard(nextRow, nextCol);
        }

        for (int num : shuffledNumbers()) {
            if (isValidPlacement(solution, row, col, num)) {
                solution[row][col] = num;
                if (solveSolutionBoard(nextRow, nextCol)) {
                    return true;
                }
                solution[row][col] = 0;
            }
        }
        return false;
    }

    private boolean hasUniqueSolution() {
        int[][] tempGrid = new int[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            System.arraycopy(grid[row], 0, tempGrid[row], 0, BOARD_SIZE);
        }
        return countSolutions(tempGrid, 0, 0) == 1;
    }

    private int countSolutions(int[][] board, int row, int col) {
        if (row == BOARD_SIZE) {
            return 1;
        }

        int nextRow = col == BOARD_SIZE - 1 ? row + 1 : row;
        int nextCol = (col + 1) % BOARD_SIZE;

        if (board[row][col] != 0) {
            return countSolutions(board, nextRow, nextCol);
        }

        int count = 0;
        for (int num = 1; num <= BOARD_SIZE; num++) {
            if (isValidPlacement(board, row, col, num)) {
                board[row][col] = num;
                count += countSolutions(board, nextRow, nextCol);
                board[row][col] = 0;
                if (count > 1) {
                    return count;
                }
            }
        }
        return count;
    }

    private boolean isValidPlacement(int[][] board, int row, int col, int num) {
        int current = board[row][col];
        board[row][col] = 0;

        for (int i = 0; i < BOARD_SIZE; i++) {
            if (board[row][i] == num || board[i][col] == num) {
                board[row][col] = current;
                return false;
            }
        }

        int boxRow = row - row % BOX_SIZE;
        int boxCol = col - col % BOX_SIZE;
        for (int i = boxRow; i < boxRow + BOX_SIZE; i++) {
            for (int j = boxCol; j < boxCol + BOX_SIZE; j++) {
                if (board[i][j] == num) {
                    board[row][col] = current;
                    return false;
                }
            }
        }

        board[row][col] = current;
        return true;
    }

    private List<Integer> shuffledNumbers() {
        List<Integer> numbers = new ArrayList<>();
        for (int i = 1; i <= BOARD_SIZE; i++) {
            numbers.add(i);
        }
        Collections.shuffle(numbers, random);
        return numbers;
    }

    private void clearBoards() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                grid[row][col] = 0;
                solution[row][col] = 0;
                initialGrid[row][col] = 0;
                isFixed[row][col] = false;
            }
        }
    }

    private boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }
}
