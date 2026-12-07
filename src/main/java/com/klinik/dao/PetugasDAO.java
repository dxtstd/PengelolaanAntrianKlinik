package com.klinik.dao;

import com.klinik.config.DatabaseConnection;
import com.klinik.model.Petugas;
import com.klinik.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDAO {
  public Petugas login(String username, String password) throws SQLException {
    if (username == null || password == null) {
      return null;
    }

    String sql = """
        SELECT id_petugas, nama_petugas, username
        FROM petugas
        WHERE username = ? AND password = ?
        """;

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, username);
      statement.setString(2, PasswordUtil.sha256(password));

      try (ResultSet result = statement.executeQuery()) {
        if (result.next()) {
          return new Petugas(
              result.getInt("id_petugas"),
              result.getString("nama_petugas"),
              result.getString("username"),
              null
          );
        }
      }
    }

    return null;
  }
}
