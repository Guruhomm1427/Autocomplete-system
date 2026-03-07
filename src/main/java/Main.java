package com.example.autocomplete;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class Main extends Application {

    List<String> words = Arrays.asList(
            "apple","application","apply","banana","beautiful","because",
            "computer","connection","control","data","database","design",
            "hello","help","house","java","javafx","system","sentence","suggestion"
    );

    @Override
    public void start(Stage stage) {

        Label title = new Label("Welcome 👋");
        title.setStyle("-fx-font-size:28px; -fx-font-weight:bold; -fx-text-fill:white;");

        Label subtitle = new Label("What do you like to do?");
        subtitle.setStyle("-fx-font-size:16px; -fx-text-fill:#cbd5e1;");

        Button autoButton = new Button("Autocompletion");
        Button sentenceButton = new Button("Sentence Generation");

        autoButton.setStyle(
                "-fx-font-size:14px;" +
                        "-fx-background-color:#2563eb;" +
                        "-fx-text-fill:white;" +
                        "-fx-background-radius:10;" +
                        "-fx-padding:10 20;"
        );

        sentenceButton.setStyle(
                "-fx-font-size:14px;" +
                        "-fx-background-color:#16a34a;" +
                        "-fx-text-fill:white;" +
                        "-fx-background-radius:10;" +
                        "-fx-padding:10 20;"
        );

        VBox dynamicArea = new VBox(10);

        // AUTOCOMPLETE BUTTON ACTION
        autoButton.setOnAction(e -> {

            dynamicArea.getChildren().clear();

            Label prompt = new Label("Start typing a word:");
            prompt.setStyle("-fx-text-fill:white; -fx-font-size:14px;");

            TextField input = new TextField();
            input.setPromptText("Type here...");

            ListView<String> suggestions = new ListView<>();
            suggestions.setPrefHeight(120);

            input.textProperty().addListener((obs, oldText, newText) -> {

                if(newText.isEmpty()){
                    suggestions.getItems().clear();
                    return;
                }

                List<String> result = words.stream()
                        .filter(w -> w.startsWith(newText.toLowerCase()))
                        .collect(Collectors.toList());

                suggestions.getItems().setAll(result);
            });

            dynamicArea.getChildren().addAll(prompt,input,suggestions);
        });


        // SENTENCE GENERATION BUTTON ACTION
        sentenceButton.setOnAction(e -> {

            dynamicArea.getChildren().clear();

            Label prompt = new Label("Enter your sentence prompt:");
            prompt.setStyle("-fx-text-fill:white; -fx-font-size:14px;");

            TextArea sentenceArea = new TextArea();
            sentenceArea.setPromptText("Type your sentence here...");
            sentenceArea.setPrefHeight(200);

            dynamicArea.getChildren().addAll(prompt,sentenceArea);
        });


        VBox root = new VBox(20);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(30));
        root.getChildren().addAll(title,subtitle,autoButton,sentenceButton,dynamicArea);

        root.setStyle("-fx-background-color: linear-gradient(to bottom right,#0f172a,#1e293b);");

        Scene scene = new Scene(root,700,500);

        stage.setTitle("AI Text Assistant");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}