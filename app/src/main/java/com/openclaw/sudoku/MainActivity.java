package com.openclaw.sudoku;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;

import com.openclaw.sudoku.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final int BOARD_SIZE = 9;
    private static final int PAGE_SWIPE_DISTANCE = 160;
    private static final int PAGE_SWIPE_VELOCITY = 350;
    private static final long PAGE_TURN_DURATION_MS = 180L;

    private ActivityMainBinding binding;
    private SudokuGame game;
    private GestureDetector pageTurnDetector;
    private Button[][] cells;
    private Button[] numberButtons;
    private TextView[] numberCounters;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private boolean victoryShown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        game = new SudokuGame();
        cells = new Button[BOARD_SIZE][BOARD_SIZE];
        numberButtons = new Button[BOARD_SIZE + 1];
        numberCounters = new TextView[BOARD_SIZE + 1];

        createGridCells();
        createNumberPad();
        initUI();
        newGame();
    }

    private void initUI() {
        pageTurnDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private boolean downStartedOnBoard;

            @Override
            public boolean onDown(MotionEvent e) {
                downStartedOnBoard = isTouchInsideView(binding.boardContainer, e);
                return downStartedOnBoard;
            }

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (!downStartedOnBoard || e1 == null || e2 == null) {
                    return false;
                }

                float distanceX = e2.getX() - e1.getX();
                float distanceY = e2.getY() - e1.getY();
                if (Math.abs(distanceX) > Math.abs(distanceY)
                        && Math.abs(distanceX) >= PAGE_SWIPE_DISTANCE
                        && Math.abs(velocityX) >= PAGE_SWIPE_VELOCITY) {
                    playNewGamePageTurn(distanceX > 0 ? 1 : -1);
                    return true;
                }
                return false;
            }
        });

        binding.boardContainer.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                updateBoardSize(right - left, bottom - top));
        binding.difficultySlider.setProgress(SudokuGame.DIFFICULTY_NORMAL);
        binding.difficultySlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                game.setDifficulty(progress);
                binding.difficultyText.setText(getString(R.string.difficulty_format, game.getDifficulty()));
                if (fromUser) {
                    newGame();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (pageTurnDetector != null) {
            pageTurnDetector.onTouchEvent(ev);
        }
        return super.dispatchTouchEvent(ev);
    }

    private void createGridCells() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                AppCompatButton cell = new AppCompatButton(this);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                        GridLayout.spec(row, 1f),
                        GridLayout.spec(col, 1f)
                );
                params.width = 0;
                params.height = 0;
                applyCellMargins(params, row, col);
                cell.setLayoutParams(params);
                cell.setPadding(0, 0, 0, 0);
                cell.setTextSize(18f);
                cell.setAllCaps(false);
                cell.setMinHeight(0);
                cell.setMinWidth(0);
                cell.setMinimumHeight(0);
                cell.setMinimumWidth(0);
                cell.setStateListAnimator(null);

                final int currentRow = row;
                final int currentCol = col;
                cell.setOnClickListener(v -> selectCell(currentRow, currentCol));

                cells[row][col] = cell;
                binding.grid.addView(cell);
            }
        }
    }

    private void createNumberPad() {
        for (int i = 1; i <= 9; i++) {
            final int number = i;
            binding.numberPad.addView(createNumberPadNumberButton(number));
        }
        binding.numberPad.addView(createNumberPadButton(getString(R.string.clear_cell), this::clearSelectedCell));
    }

    private FrameLayout createNumberPadNumberButton(int number) {
        FrameLayout container = new FrameLayout(this);
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = getResources().getDimensionPixelSize(R.dimen.number_pad_button_height);
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        container.setLayoutParams(params);

        Button button = createNumberPadButton(String.valueOf(number), () -> applyNumber(number));
        button.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        TextView counter = new TextView(this);
        FrameLayout.LayoutParams counterParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.BOTTOM | android.view.Gravity.END
        );
        int counterMargin = getResources().getDimensionPixelSize(R.dimen.number_pad_counter_margin);
        counterParams.setMargins(0, 0, counterMargin, counterMargin);
        counter.setLayoutParams(counterParams);
        counter.setGravity(android.view.Gravity.CENTER);
        counter.setMinWidth(getResources().getDimensionPixelSize(R.dimen.number_pad_counter_size));
        counter.setMinHeight(getResources().getDimensionPixelSize(R.dimen.number_pad_counter_size));
        counter.setTextColor(ContextCompat.getColor(this, R.color.number_counter_text));
        counter.setTextSize(12f);
        counter.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        counter.setBackground(ContextCompat.getDrawable(this, R.drawable.number_counter_background));
        counter.setElevation(getResources().getDimensionPixelSize(R.dimen.number_pad_counter_elevation));

        container.addView(button);
        container.addView(counter);
        counter.bringToFront();

        numberButtons[number] = button;
        numberCounters[number] = counter;
        return container;
    }

    private Button createNumberPadButton(String text, Runnable action) {
        AppCompatButton button = new AppCompatButton(this);
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = getResources().getDimensionPixelSize(R.dimen.number_pad_button_height);
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        button.setLayoutParams(params);
        button.setText(text);
        button.setAllCaps(false);
        button.setTextSize(20f);
        button.setTextColor(ContextCompat.getColor(this, R.color.editable_text));
        button.setBackground(ContextCompat.getDrawable(this, R.drawable.number_button_background));
        button.setMinHeight(0);
        button.setMinWidth(0);
        button.setMinimumHeight(0);
        button.setMinimumWidth(0);
        button.setStateListAnimator(null);
        button.setOnClickListener(v -> action.run());
        return button;
    }

    private void updateBoardSize(int availableWidth, int availableHeight) {
        int size = Math.min(availableWidth, availableHeight);
        if (size <= 0) {
            return;
        }

        ViewGroup.LayoutParams params = binding.grid.getLayoutParams();
        if (params.width != size || params.height != size) {
            params.width = size;
            params.height = size;
            binding.grid.setLayoutParams(params);
        }

        ViewGroup.LayoutParams containerParams = binding.boardContainer.getLayoutParams();
        if (containerParams.height != size) {
            containerParams.height = size;
            if (containerParams instanceof LinearLayout.LayoutParams) {
                ((LinearLayout.LayoutParams) containerParams).weight = 0f;
            }
            binding.boardContainer.setLayoutParams(containerParams);
        }
    }

    private void applyCellMargins(GridLayout.LayoutParams params, int row, int col) {
        int boxStroke = getResources().getDimensionPixelSize(R.dimen.box_stroke);
        int left = col == 0 ? boxStroke : (col % 3 == 0 ? boxStroke : 0);
        int top = row == 0 ? boxStroke : (row % 3 == 0 ? boxStroke : 0);
        int right = col == BOARD_SIZE - 1 ? boxStroke : 0;
        int bottom = row == BOARD_SIZE - 1 ? boxStroke : 0;
        params.setMargins(left, top, right, bottom);
    }

    private void newGame() {
        game.setDifficulty(binding.difficultySlider.getProgress());
        game.generatePuzzle();
        victoryShown = false;
        hideVictoryBanner();
        clearSelection();
        updateBoard();
    }

    private void playNewGamePageTurn(int direction) {
        float travel = binding.boardContainer.getWidth() * direction;
        if (travel == 0f) {
            newGame();
            return;
        }

        binding.grid.animate().cancel();
        binding.victoryBanner.animate().cancel();
        binding.grid.animate()
                .translationX(travel)
                .alpha(0f)
                .setDuration(PAGE_TURN_DURATION_MS)
                .withEndAction(() -> {
                    newGame();
                    binding.grid.setTranslationX(-travel);
                    binding.grid.setAlpha(0f);
                    binding.grid.animate()
                            .translationX(0f)
                            .alpha(1f)
                            .setDuration(PAGE_TURN_DURATION_MS)
                            .start();
                })
                .start();
    }

    private boolean isTouchInsideView(View view, MotionEvent event) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        float rawX = event.getRawX();
        float rawY = event.getRawY();
        return rawX >= location[0]
                && rawX <= location[0] + view.getWidth()
                && rawY >= location[1]
                && rawY <= location[1] + view.getHeight();
    }

    private void resetGame() {
        game.reset();
        victoryShown = false;
        hideVictoryBanner();
        clearSelection();
        updateBoard();
    }

    private void checkSolution() {
        if (game.checkCorrect()) {
            playVictoryEffect();
        } else if (game.checkComplete()) {
            Toast.makeText(this, R.string.incorrect_message, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, R.string.incomplete_message, Toast.LENGTH_SHORT).show();
        }
    }

    private void solveGame() {
        game.solve();
        updateBoard();
        playVictoryEffect();
    }

    private void updateBoard() {
        int[][] grid = game.getGrid();
        int selectedValue = hasSelection() ? grid[selectedRow][selectedCol] : 0;

        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Button cell = cells[row][col];
                int cellValue = grid[row][col];
                cell.setText(cellValue == 0 ? "" : String.valueOf(cellValue));

                boolean fixed = game.isFixedCell(row, col);
                boolean selected = row == selectedRow && col == selectedCol;
                boolean related = hasSelection() && !selected
                        && (row == selectedRow || col == selectedCol);
                boolean matchingNumber = selectedValue != 0 && cellValue == selectedValue;
                cell.setTextColor(ContextCompat.getColor(
                        this,
                        matchingNumber ? R.color.matching_number_text
                                : (fixed ? R.color.fixed_text : R.color.editable_text)
                ));
                cell.setBackground(createCellBackground(fixed, selected, related));
            }
        }

        binding.difficultyText.setText(getString(R.string.difficulty_format, game.getDifficulty()));
        updateNumberPadCounts(grid);
    }

    private void updateNumberPadCounts(int[][] grid) {
        int[] filledCounts = new int[BOARD_SIZE + 1];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                int value = grid[row][col];
                if (value >= 1 && value <= BOARD_SIZE) {
                    filledCounts[value]++;
                }
            }
        }

        for (int number = 1; number <= BOARD_SIZE; number++) {
            int remaining = BOARD_SIZE - filledCounts[number];
            numberCounters[number].setText(String.valueOf(remaining));
            numberButtons[number].setEnabled(remaining > 0);
        }
    }

    private GradientDrawable createCellBackground(boolean fixed, boolean selected, boolean related) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setCornerRadius(getResources().getDimensionPixelSize(R.dimen.cell_corner_radius));
        drawable.setColor(ContextCompat.getColor(
                this,
                selected
                        ? (fixed ? R.color.selected_fixed_cell : R.color.selected_editable_cell)
                        : related
                        ? (fixed ? R.color.related_fixed_cell : R.color.related_editable_cell)
                        : (fixed ? R.color.fixed_cell : R.color.editable_cell)
        ));
        drawable.setStroke(
                getResources().getDimensionPixelSize(selected ? R.dimen.box_stroke : R.dimen.cell_stroke),
                ContextCompat.getColor(
                        this,
                        selected ? R.color.selected_border
                                : related ? R.color.related_border
                                : R.color.grid_border
                )
        );
        return drawable;
    }

    private void selectCell(int row, int col) {
        selectedRow = row;
        selectedCol = col;
        updateBoard();

        if (game.isFixedCell(row, col)) {
            Toast.makeText(this, R.string.fixed_cell_message, Toast.LENGTH_SHORT).show();
        }
    }

    private void applyNumber(int number) {
        if (!hasSelection()) {
            return;
        }

        if (game.isFixedCell(selectedRow, selectedCol)) {
            Toast.makeText(this, R.string.fixed_cell_message, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!game.isCorrectValue(selectedRow, selectedCol, number)) {
            playInvalidNumberEffect(number);
            return;
        }

        if (game.setNumber(selectedRow, selectedCol, number)) {
            updateBoard();
            if (game.checkCorrect()) {
                playVictoryEffect();
            }
        } else {
            playInvalidNumberEffect(number);
        }
    }

    private void clearSelectedCell() {
        if (!hasSelection() || game.isFixedCell(selectedRow, selectedCol)) {
            return;
        }

        game.clearCell(selectedRow, selectedCol);
        victoryShown = false;
        hideVictoryBanner();
        updateBoard();
    }

    private boolean hasSelection() {
        return selectedRow >= 0 && selectedCol >= 0;
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
    }

    private void playVictoryEffect() {
        if (victoryShown) {
            Toast.makeText(this, R.string.solved_message, Toast.LENGTH_LONG).show();
            return;
        }

        victoryShown = true;
        clearSelection();
        updateBoard();

        Toast.makeText(this, R.string.solved_message, Toast.LENGTH_LONG).show();
        showVictoryBanner();
        playBoardVictoryPulse();
        playCellVictoryWave();
    }

    private void showVictoryBanner() {
        binding.victoryBanner.setVisibility(View.VISIBLE);
        binding.victoryBanner.setAlpha(0f);
        binding.victoryBanner.setScaleX(0.72f);
        binding.victoryBanner.setScaleY(0.72f);

        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(binding.victoryBanner, "alpha", 0f, 1f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(binding.victoryBanner, "scaleX", 0.72f, 1.08f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(binding.victoryBanner, "scaleY", 0.72f, 1.08f, 1f);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.setDuration(520);
        animatorSet.setInterpolator(new OvershootInterpolator());
        animatorSet.playTogether(fadeIn, scaleX, scaleY);
        animatorSet.start();
    }

    private void hideVictoryBanner() {
        if (binding == null) {
            return;
        }

        binding.victoryBanner.animate().cancel();
        binding.victoryBanner.setVisibility(View.GONE);
        binding.victoryBanner.setAlpha(0f);
        binding.victoryBanner.setScaleX(1f);
        binding.victoryBanner.setScaleY(1f);
        binding.grid.animate().cancel();
        binding.grid.setScaleX(1f);
        binding.grid.setScaleY(1f);
    }

    private void playBoardVictoryPulse() {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(binding.grid, "scaleX", 1f, 1.035f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(binding.grid, "scaleY", 1f, 1.035f, 1f);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.setDuration(420);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.playTogether(scaleX, scaleY);
        animatorSet.start();
    }

    private void playCellVictoryWave() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Button cell = cells[row][col];
                int delay = (row + col) * 38;
                cell.animate().cancel();
                cell.animate()
                        .scaleX(1.08f)
                        .scaleY(1.08f)
                        .setStartDelay(delay)
                        .setDuration(140)
                        .withStartAction(() -> cell.setBackground(createVictoryCellBackground()))
                        .withEndAction(() -> cell.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setStartDelay(0)
                                .setDuration(180)
                                .start())
                        .start();
            }
        }
        binding.grid.postDelayed(this::updateBoard, 940);
    }

    private void playInvalidNumberEffect(int number) {
        if (!hasSelection()) {
            return;
        }

        Button cell = cells[selectedRow][selectedCol];
        cell.setText(String.valueOf(number));
        cell.setTextColor(ContextCompat.getColor(this, R.color.error_text));
        cell.setBackground(createErrorCellBackground());

        ObjectAnimator shakeLeft = ObjectAnimator.ofFloat(cell, "translationX", 0f, -18f, 18f, -12f, 12f, 0f);
        ObjectAnimator pulseX = ObjectAnimator.ofFloat(cell, "scaleX", 1f, 1.08f, 1f);
        ObjectAnimator pulseY = ObjectAnimator.ofFloat(cell, "scaleY", 1f, 1.08f, 1f);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.setDuration(320);
        animatorSet.playTogether(shakeLeft, pulseX, pulseY);
        animatorSet.start();

        cell.postDelayed(() -> {
            game.clearCell(selectedRow, selectedCol);
            cell.setTranslationX(0f);
            cell.setScaleX(1f);
            cell.setScaleY(1f);
            updateBoard();
        }, 360);
    }

    private GradientDrawable createErrorCellBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(ContextCompat.getColor(this, R.color.error_cell));
        drawable.setStroke(
                getResources().getDimensionPixelSize(R.dimen.box_stroke),
                ContextCompat.getColor(this, R.color.error_border)
        );
        return drawable;
    }

    private GradientDrawable createVictoryCellBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(ContextCompat.getColor(this, R.color.victory_cell));
        drawable.setStroke(
                getResources().getDimensionPixelSize(R.dimen.cell_stroke),
                ContextCompat.getColor(this, R.color.victory_border_cell)
        );
        return drawable;
    }
}
