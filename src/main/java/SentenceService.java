package com.example.autocomplete;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;

public class SentenceService {

    public static String generateSentence(int maxWords) {
        String sql = "{CALL sp_generate_bigram_sentence(?)}";

        try (Connection conn = DatabaseConnection.connect();
             CallableStatement stmt = conn.prepareCall(sql)) {

            stmt.setInt(1, maxWords);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getString(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "";
    }
}
