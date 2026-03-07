package com.example.autocomplete;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class Main extends Application {

    // MySQL database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/sentence_builder";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "your_password";

    private VBox dynamicArea;

    @Override
    public void start(Stage stage) {

        Label title = new Label("Welcome 👋");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("What do you like to do?");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #cbd5e1;");

        Button autoButton = new Button("Autocompletion");
        Button sentenceButton = new Button("Sentence Generation");

        autoButton.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-background-color: #2563eb;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10 20;"
        );

        sentenceButton.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-background-color: #16a34a;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10 20;"
        );

        dynamicArea = new VBox(12);

        autoButton.setOnAction(e -> showAutocompleteUI());
        sentenceButton.setOnAction(e -> showSentenceGenerationUI());

        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(30));
        root.getChildren().addAll(title, subtitle, autoButton, sentenceButton, dynamicArea);

        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);" +
                        "-fx-font-family: 'Segoe UI';"
        );

        Scene scene = new Scene(root, 750, 550);
        stage.setTitle("Sentence Builder");
        stage.setScene(scene);
        stage.show();
    }

    private void showAutocompleteUI() {
        dynamicArea.getChildren().clear();

        Label prompt = new Label("Start typing a word:");
        prompt.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        TextField input = new TextField();
        input.setPromptText("Type here...");
        input.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-background-color: #0f172a;" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: #94a3b8;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #334155;" +
                        "-fx-padding: 10;"
        );

        ListView<String> suggestions = new ListView<>();
        suggestions.setPrefHeight(180);
        suggestions.setStyle(
                "-fx-control-inner-background: #0f172a;" +
                        "-fx-background-color: #0f172a;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #334155;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;"
        );

        Label nextWordLabel = new Label("Next word suggestions:");
        nextWordLabel.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 13px;");
        nextWordLabel.setVisible(false);

        ListView<String> nextWordsList = new ListView<>();
        nextWordsList.setPrefHeight(140);
        nextWordsList.setVisible(false);
        nextWordsList.setStyle(
                "-fx-control-inner-background: #0f172a;" +
                        "-fx-background-color: #0f172a;" +
                        "-fx-text-fill: white;" +
                        "-fx-border-color: #334155;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;"
        );

        input.textProperty().addListener((obs, oldText, newText) -> {
            if (newText == null || newText.trim().isEmpty()) {
                suggestions.getItems().clear();
                nextWordsList.getItems().clear();
                nextWordLabel.setVisible(false);
                nextWordsList.setVisible(false);
                return;
            }

            List<String> result = getSuggestions(newText.trim());
            suggestions.getItems().setAll(result);
            nextWordLabel.setVisible(false);
            nextWordsList.setVisible(false);
            nextWordsList.getItems().clear();
        });

        suggestions.setOnMouseClicked(event -> {
            String selectedWord = suggestions.getSelectionModel().getSelectedItem();
            if (selectedWord != null) {
                input.setText(selectedWord);

                List<String> nextWords = getNextWords(selectedWord);
                nextWordsList.getItems().setAll(nextWords);

                if (!nextWords.isEmpty()) {
                    nextWordLabel.setVisible(true);
                    nextWordsList.setVisible(true);
                }
            }
        });

        nextWordsList.setOnMouseClicked(event -> {
            String selectedNextWord = nextWordsList.getSelectionModel().getSelectedItem();
            if (selectedNextWord != null) {
                String currentText = input.getText().trim();
                input.setText(currentText + " " + selectedNextWord);

                List<String> nextWords = getNextWords(selectedNextWord);
                nextWordsList.getItems().setAll(nextWords);
            }
        });

        dynamicArea.getChildren().addAll(prompt, input, suggestions, nextWordLabel, nextWordsList);
    }

    private void showSentenceGenerationUI() {
        dynamicArea.getChildren().clear();

        Label prompt = new Label("Generate a sentence from your database:");
        prompt.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        TextField maxWordsField = new TextField("10");
        maxWordsField.setPromptText("Enter max words");
        maxWordsField.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-background-color: #0f172a;" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: #94a3b8;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #334155;" +
                        "-fx-padding: 10;"
        );

        Button generateButton = new Button("Generate Sentence");
        generateButton.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-background-color: #22c55e;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-padding: 10 20;"
        );

        TextArea sentenceArea = new TextArea();
        sentenceArea.setPromptText("Generated sentence will appear here...");
        sentenceArea.setWrapText(true);
        sentenceArea.setPrefHeight(220);
        sentenceArea.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-background-color: #0f172a;" +
                        "-fx-text-fill: white;" +
                        "-fx-prompt-text-fill: #94a3b8;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-color: #334155;" +
                        "-fx-padding: 12;"
        );

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #facc15; -fx-font-size: 13px;");

        generateButton.setOnAction(e -> {
            try {
                int maxWords = Integer.parseInt(maxWordsField.getText().trim());
                String sentence = generateSentence(maxWords);

                if (sentence != null && !sentence.isEmpty()) {
                    sentenceArea.setText(sentence);
                    statusLabel.setText("Sentence generated successfully.");
                } else {
                    sentenceArea.setText("");
                    statusLabel.setText("No sentence generated. Check your database data.");
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Please enter a valid number.");
            }
        });

        dynamicArea.getChildren().addAll(prompt, maxWordsField, generateButton, sentenceArea, statusLabel);
    }

    // DATABASE CONNECTION
    private Connection connect() throws Exception {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // AUTOCOMPLETE SUGGESTIONS FROM word TABLE
    private List<String> getSuggestions(String prefix) {
        List<String> suggestions = new ArrayList<>();

        String sql = "SELECT word_text FROM word WHERE word_text LIKE ? ORDER BY total_count DESC LIMIT 10";

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, prefix.toLowerCase() + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                suggestions.add(rs.getString("word_text"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return suggestions;
    }

    // NEXT WORD SUGGESTIONS FROM word_follows TABLE
    private List<String> getNextWords(String currentWord) {
        List<String> nextWords = new ArrayList<>();

        String sql = """
                SELECT w2.word_text
                FROM word_follows wf
                JOIN word w1 ON wf.word_id = w1.id
                JOIN word w2 ON wf.next_word_id = w2.id
                WHERE w1.word_text = ?
                ORDER BY wf.follow_count DESC
                LIMIT 5
                """;

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, currentWord.toLowerCase());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                nextWords.add(rs.getString("word_text"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return nextWords;
    }

    // CALL STORED PROCEDURE sp_generate_bigram_sentence(max_words)
    private String generateSentence(int maxWords) {
        String sentence = "";

        String sql = "{CALL sp_generate_bigram_sentence(?)}";

        try (Connection conn = connect();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, maxWords);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                sentence = rs.getString(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return sentence;
    }

    public static void main(String[] args) {
        launch();
    }
}