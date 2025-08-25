package org.example.fp;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.scene.control.TextField;
import java.util.*;
import java.io.*;

public class HelloApplication extends Application {
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        showMenu();
    }

    private void showMenu() {
        Button btnEasy = new Button("Начинающий (9x9, 10 мин)");
        Button btnMedium = new Button("Средний (16x16, 40 мин)");
        Button btnHard = new Button("Эксперт (16x30, 99 мин)");
        Button btnCustom = new Button("Свой режим...");
        Button btnRecords = new Button("Таблица рекордов");

        btnEasy.setOnAction(e -> startGame(9, 9, 10));
        btnMedium.setOnAction(e -> startGame(16, 16, 40));
        btnHard.setOnAction(e -> startGame(16, 30, 99));
        btnCustom.setOnAction(e -> showCustomDialog());
        btnRecords.setOnAction(e -> showRecords());

        VBox menu = new VBox(10);
        menu.setPadding(new Insets(20));
        menu.getChildren().addAll(
                new javafx.scene.control.Label("Выберите уровень:"),
                btnEasy, btnMedium, btnHard, btnCustom, btnRecords
        );

        Scene scene = new Scene(menu, 320, 270);
        primaryStage.setTitle("Сапёр");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void showCustomDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Свой режим");

        TextField rowsInput = new TextField();
        rowsInput.setPromptText("Строки");
        TextField colsInput = new TextField();
        colsInput.setPromptText("Столбцы");
        TextField minesInput = new TextField();
        minesInput.setPromptText("Мины");

        Button startBtn = new Button("Начать игру");
        startBtn.setOnAction(e -> {
            try {
                int rows = Integer.parseInt(rowsInput.getText());
                int cols = Integer.parseInt(colsInput.getText());
                int mines = Integer.parseInt(minesInput.getText());

                if (rows < 1 || cols < 1) {
                    showError("Размеры должны быть больше 0!");
                    return;
                }
                if (mines < 0) {
                    showError("Мин не может быть меньше 0!");
                    return;
                }
                if (mines >= rows * cols) {
                    showError("Слишком много мин! Должно быть меньше, чем клеток.");
                    return;
                }

                dialog.close();
                startGame(rows, cols, mines);
            } catch (Exception ex) {
                showError("Введите числа!");
            }
        });

        HBox inputs = new HBox(10);
        inputs.getChildren().addAll(rowsInput, colsInput, minesInput);

        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));
        layout.getChildren().addAll(
                new javafx.scene.control.Label("Свой режим:"),
                inputs,
                startBtn
        );

        Scene scene = new Scene(layout, 300, 150);
        dialog.setScene(scene);
        dialog.show();
    }

    private void showRecords() {
        File file = new File("records.txt");
        if (!file.exists()) {
            showAlert("Рекордов ещё нет!");
            return;
        }

        List<String[]> records = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    records.add(parts);
                }
            }
        } catch (IOException e) {
            showAlert("Ошибка чтения файла!");
            return;
        }

        records.sort((a, b) -> Integer.compare(Integer.parseInt(a[1]), Integer.parseInt(b[1])));

        Map<String, List<String[]>> byDifficulty = new HashMap<>();
        for (String[] rec : records) {
            String diff = rec[2];
            byDifficulty.computeIfAbsent(diff, k -> new ArrayList<>()).add(rec);
        }

        StringBuilder text = new StringBuilder();
        for (String diff : Arrays.asList("Начинающий", "Средний", "Эксперт", "Свой")) {
            List<String[]> list = byDifficulty.get(diff);
            if (list == null || list.isEmpty()) continue;

            text.append("\n").append(diff).append(" — Топ-10:\n");
            for (int i = 0; i < Math.min(10, list.size()); i++) {
                String[] r = list.get(i);
                text.append((i + 1)).append(". ").append(r[0])
                        .append(" — ").append(r[1]).append(" с\n");
            }
        }

        if (text.length() == 0) {
            text.append("Пока никто не победил.");
        }

        showAlert("Таблица рекордов:\n" + text.toString());
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Рекорды");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void startGame(int rows, int cols, int mines) {
        GameBoard board = new GameBoard(rows, cols, mines);
        double width = Math.max(500, cols * 41 + 50);
        double height = rows * 41 + 120;
        Scene scene = new Scene(board, width, height);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}