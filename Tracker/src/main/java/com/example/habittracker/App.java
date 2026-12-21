package com.example.habittracker;

import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class App extends Application {

    private static final Path FILE = Paths.get("habits.txt");
    private final List<Habit> habits = new ArrayList<>();
    private VBox listBox;
    private Label progressLabel;
    private ProgressBar progressBar;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        loadHabits();


        Label title = new Label("Мои привычки");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setTextFill(Color.web("#f5f5f7"));

        Label subtitle = new Label("Отмечай выполненные — прогресс растёт");
        subtitle.setTextFill(Color.web("#9aa0a6"));
        subtitle.setFont(Font.font(13));

        VBox header = new VBox(4, title, subtitle);
        header.setPadding(new Insets(24, 24, 8, 24));

        progressLabel = new Label();
        progressLabel.setTextFill(Color.web("#8ab4f8"));
        progressLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));

        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(400);
        progressBar.setPrefHeight(10);
        progressBar.setStyle("-fx-accent: #4d6bfe;");

        VBox progressBox = new VBox(6, progressLabel, progressBar);
        progressBox.setPadding(new Insets(0, 24, 16, 24));


        listBox = new VBox(12);
        listBox.setPadding(new Insets(0, 24, 24, 24));

        ScrollPane scroll = new ScrollPane(listBox);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #121318; -fx-background-color: #121318;");
        scroll.setPrefHeight(400);
        VBox.setVgrow(scroll, Priority.ALWAYS);


        TextField input = new TextField();
        input.setPromptText("Новая привычка...");
        input.setPrefWidth(260);
        input.setStyle("-fx-background-color: #1e2029; -fx-text-fill: #f5f5f7; "
                + "-fx-prompt-text-fill: #6b7280; -fx-background-radius: 10; "
                + "-fx-padding: 10 14 10 14; -fx-border-color: transparent;");

        Button addBtn = new Button("+ Добавить");
        addBtn.setStyle("-fx-background-color: #4d6bfe; -fx-text-fill: white; "
                + "-fx-background-radius: 10; -fx-padding: 10 18 10 18; "
                + "-fx-font-weight: bold; -fx-cursor: hand;");

        addBtn.setOnAction(e -> {
            String text = input.getText().trim();
            if (text.isEmpty()) return;
            Habit h = new Habit(text, false);
            habits.add(h);
            input.clear();
            saveHabits();
            refresh();
        });

        HBox addBox = new HBox(10, input, addBtn);
        addBox.setAlignment(Pos.CENTER_LEFT);
        addBox.setPadding(new Insets(16, 24, 20, 24));

        VBox root = new VBox(header, progressBox, scroll, addBox);
        root.setStyle("-fx-background-color: #121318;");

        Scene scene = new Scene(root, 560, 640);
        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm());

        stage.setTitle("Habit Tracker");
        stage.setScene(scene);
        stage.show();

        refresh();
    }


    private void refresh() {
        listBox.getChildren().clear();

        for (Habit h : habits) {
            HBox card = createCard(h);
            listBox.getChildren().add(card);
        }

        long done = habits.stream().filter(h -> h.done).count();
        int total = habits.size();
        double progress = total == 0 ? 0 : (double) done / total;

        progressLabel.setText("Выполнено " + done + " из " + total);
        progressBar.setProgress(progress);
    }


    private HBox createCard(Habit h) {
        Label name = new Label(h.name);
        name.setTextFill(h.done ? Color.web("#6b7280") : Color.web("#f5f5f7"));
        name.setFont(Font.font("System", FontWeight.SEMI_BOLD, 15));
        if (h.done) name.setStyle("-fx-strikethrough: true;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button toggle = new Button(h.done ? "✔ Готово" : "Отметить");
        toggle.setStyle(h.done
                ? "-fx-background-color: #1f3b2a; -fx-text-fill: #4ade80; "
                  + "-fx-background-radius: 8; -fx-padding: 6 14 6 14; -fx-cursor: hand;"
                : "-fx-background-color: #2a2d3a; -fx-text-fill: #c7c9d1; "
                  + "-fx-background-radius: 8; -fx-padding: 6 14 6 14; -fx-cursor: hand;");

        toggle.setOnAction(e -> {
            h.done = !h.done;
            animateToggle(toggle);
            saveHabits();
            refresh();
        });

        Button del = new Button("✕");
        del.setStyle("-fx-background-color: transparent; -fx-text-fill: #6b7280; "
                + "-fx-font-size: 14; -fx-cursor: hand;");
        del.setOnAction(e -> {
            habits.remove(h);
            saveHabits();
            refresh();
        });

        HBox card = new HBox(12, name, spacer, toggle, del);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(16, 18, 16, 18));
        card.setStyle("-fx-background-color: #1a1c24; -fx-background-radius: 14; "
                + "-fx-border-color: #262a36; -fx-border-radius: 14; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 12, 0, 0, 4);");
        return card;
    }


    private void animateToggle(Button btn) {
        ScaleTransition st = new ScaleTransition(Duration.millis(140), btn);
        st.setFromX(1); st.setFromY(1);
        st.setToX(1.12); st.setToY(1.12);
        st.setAutoReverse(true);
        st.setCycleCount(2);
        st.play();
    }



    private void loadHabits() {
        if (!Files.exists(FILE)) return;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] p = line.split("\\|", 2);
                if (p.length == 2) {
                    habits.add(new Habit(p[0], Boolean.parseBoolean(p[1])));
                }
            }
        } catch (IOException ignored) {}
    }

    private void saveHabits() {
        List<String> lines = new ArrayList<>();
        for (Habit h : habits) {
            lines.add(h.name + "|" + h.done);
        }
        try {
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException ignored) {}
    }


    private static class Habit {
        String name;
        boolean done;
        Habit(String name, boolean done) {
            this.name = name;
            this.done = done;
        }
    }
}
