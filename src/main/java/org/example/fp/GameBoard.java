package org.example.fp;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.geometry.Insets;
import javafx.scene.input.MouseButton;
import javafx.animation.AnimationTimer;
import javafx.scene.control.TextInputDialog;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Optional;

public class GameBoard extends VBox {

    private int ROWS, COLS, MINES;

    private boolean[][] isMine;
    private boolean[][] isOpen;
    private boolean[][] isFlagged;
    private boolean[][] isQuestioned;
    private int[][] adjacentMines;
    private Button[][] buttons;

    private Label smileLabel;
    private Label timerLabel;
    private Label mineCounterLabel;

    private boolean gameOver = false;
    private boolean firstClick = true;
    private int flaggedCount = 0;

    private int seconds = 0;
    private long startTime = 0;
    private AnimationTimer timer;

    public GameBoard(int rows, int cols, int mines) {
        this.ROWS = rows;
        this.COLS = cols;
        this.MINES = mines;
        createUI();
        startNewGame();
    }

    private void createUI() {
        HBox top = new HBox(10);
        top.setPadding(new Insets(10));
        top.setStyle("-fx-background-color: #ddd;");
        top.setSpacing(20);

        mineCounterLabel = new Label(String.format("%03d", MINES));
        mineCounterLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: red; -fx-font-weight: bold;");

        smileLabel = new Label("😊");
        smileLabel.setStyle("-fx-font-size: 20px; -fx-cursor: hand;");
        smileLabel.setOnMouseClicked(e -> startNewGame());

        timerLabel = new Label("000");
        timerLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: red; -fx-font-weight: bold;");

        top.getChildren().addAll(mineCounterLabel, smileLabel, timerLabel);

        GridPane grid = new GridPane();
        grid.setHgap(1);
        grid.setVgap(1);
        grid.setStyle("-fx-background-color: #808080;");

        isMine = new boolean[ROWS][COLS];
        isOpen = new boolean[ROWS][COLS];
        isFlagged = new boolean[ROWS][COLS];
        isQuestioned = new boolean[ROWS][COLS];
        adjacentMines = new int[ROWS][COLS];
        buttons = new Button[ROWS][COLS];

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Button btn = new Button();
                btn.setPrefSize(40, 40);
                btn.setStyle("-fx-font-size: 16px;");

                int fr = r, fc = c;
                btn.setOnMouseClicked(e -> {
                    if (gameOver) return;
                    if (e.getButton() == MouseButton.PRIMARY) {
                        onLeftClick(fr, fc);
                    } else if (e.getButton() == MouseButton.SECONDARY) {
                        onRightClick(fr, fc);
                    }
                });

                buttons[r][c] = btn;
                grid.add(btn, c, r);
            }
        }

        this.setSpacing(10);
        this.setPadding(new Insets(10));
        this.getChildren().addAll(top, grid);
    }

    private void startNewGame() {
        if (timer != null) {
            timer.stop();
        }

        gameOver = false;
        firstClick = true;
        flaggedCount = 0;
        seconds = 0;
        timerLabel.setText("000");
        smileLabel.setText("😊");
        mineCounterLabel.setText(String.format("%03d", MINES));

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                isMine[r][c] = false;
                isOpen[r][c] = false;
                isFlagged[r][c] = false;
                isQuestioned[r][c] = false;
                adjacentMines[r][c] = 0;
                buttons[r][c].setText("");
                buttons[r][c].setStyle("-fx-font-size: 16px;");
                buttons[r][c].setDisable(false);
            }
        }

        placeMines();
        calculateNumbers();
    }

    private void placeMines() {
        int placed = 0;
        while (placed < MINES) {
            int r = (int) (Math.random() * ROWS);
            int c = (int) (Math.random() * COLS);
            if (!isMine[r][c]) {
                isMine[r][c] = true;
                placed++;
            }
        }
    }

    private void calculateNumbers() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (isMine[r][c]) {
                    adjacentMines[r][c] = -1;
                    continue;
                }
                int count = 0;
                for (int dr = -1; dr <= 1; dr++) {
                    for (int dc = -1; dc <= 1; dc++) {
                        int nr = r + dr;
                        int nc = c + dc;
                        if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS && isMine[nr][nc]) {
                            count++;
                        }
                    }
                }
                adjacentMines[r][c] = count;
            }
        }
    }

    private void onLeftClick(int r, int c) {
        if (isOpen[r][c] || isFlagged[r][c] || isQuestioned[r][c]) return;

        if (firstClick) {
            firstClick = false;
            startTimer();
        }

        if (isMine[r][c]) {
            buttons[r][c].setText("💣");
            buttons[r][c].setStyle("-fx-text-fill: red;");
            gameOver(false);
        } else {
            openCell(r, c);
            checkWin();
        }
    }

    private void openCell(int r, int c) {
        if (r < 0 || r >= ROWS || c < 0 || c >= COLS) return;
        if (isOpen[r][c] || isFlagged[r][c] || isQuestioned[r][c]) return;

        isOpen[r][c] = true;
        buttons[r][c].setDisable(true);
        int num = adjacentMines[r][c];

        if (num == 0) {
            buttons[r][c].setText("");
            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    openCell(r + dr, c + dc);
                }
            }
        } else {
            buttons[r][c].setText(String.valueOf(num));
            setColor(num, r, c);
        }
    }

    private void setColor(int num, int r, int c) {
        String color = "black";
        if (num == 1) color = "blue";
        else if (num == 2) color = "green";
        else if (num == 3) color = "red";
        else if (num == 4) color = "purple";
        else if (num == 5) color = "maroon";
        buttons[r][c].setStyle("-fx-font-weight: bold; -fx-text-fill: " + color + ";");
    }

    private void onRightClick(int r, int c) {
        if (isOpen[r][c]) return;

        if (isFlagged[r][c]) {
            isFlagged[r][c] = false;
            isQuestioned[r][c] = true;
            buttons[r][c].setText("?");
            buttons[r][c].setStyle("-fx-text-fill: orange;");
            flaggedCount--;
        } else if (isQuestioned[r][c]) {
            isQuestioned[r][c] = false;
            buttons[r][c].setText("");
            buttons[r][c].setStyle("");
        } else {
            isFlagged[r][c] = true;
            buttons[r][c].setText("🚩");
            buttons[r][c].setStyle("-fx-text-fill: red;");
            flaggedCount++;
        }

        mineCounterLabel.setText(String.format("%03d", MINES - flaggedCount));
        checkWin();
    }

    private void checkWin() {
        int openedSafe = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (isOpen[r][c] && !isMine[r][c]) {
                    openedSafe++;
                }
            }
        }
        if (openedSafe == ROWS * COLS - MINES) {
            gameOver(true);
        }
    }

    private void gameOver(boolean win) {
        gameOver = true;
        if (timer != null) timer.stop();
        smileLabel.setText(win ? "😎" : "😵");

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (isMine[r][c] && !isFlagged[r][c]) {
                    buttons[r][c].setText("💣");
                    buttons[r][c].setStyle("-fx-text-fill: red;");
                }
                buttons[r][c].setDisable(true);
            }
        }

        if (win) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Победа!");
            dialog.setHeaderText("Вы выиграли за " + seconds + " секунд!");
            dialog.setContentText("Введите имя:");

            Optional<String> result = dialog.showAndWait();
            if (result.isPresent() && !result.get().trim().isEmpty()) {
                String name = result.get().trim();
                saveRecord(name, seconds, getDifficultyName());
            }
        }
    }

    private String getDifficultyName() {
        if (ROWS == 9 && COLS == 9 && MINES == 10) return "Начинающий";
        if (ROWS == 16 && COLS == 16 && MINES == 40) return "Средний";
        if (ROWS == 16 && COLS == 30 && MINES == 99) return "Эксперт";
        return "Свой";
    }

    private void saveRecord(String name, int time, String difficulty) {
        try {
            PrintWriter out = new PrintWriter(new FileWriter("records.txt", true));
            out.println(name + "," + time + "," + difficulty);
            out.close();
        } catch (IOException e) {
            System.out.println("Не удалось сохранить рекорд :(");
        }
    }

    private void startTimer() {
        startTime = System.nanoTime();
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (gameOver) {
                    this.stop();
                    return;
                }
                seconds = (int) ((now - startTime) / 1_000_000_000);
                timerLabel.setText(String.format("%03d", seconds));
            }
        };
        timer.start();
    }
}