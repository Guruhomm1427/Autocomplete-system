package com.example.autocomplete;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class BigramService {

    public static List<String> getNextWords(String currentWord) {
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

        try (Connection conn = DatabaseConnection.connect();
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
}
