package com.example.autocomplete;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class WordService {

    public static List<String> getSuggestions(String prefix) {
        List<String> suggestions = new ArrayList<>();

        String sql = "SELECT word_text FROM word WHERE word_text LIKE ? ORDER BY total_count DESC LIMIT 10";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, prefix + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                suggestions.add(rs.getString("word_text"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return suggestions;
    }
}