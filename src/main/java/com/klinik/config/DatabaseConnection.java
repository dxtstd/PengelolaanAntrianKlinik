package com.klinik.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
  private static final String DEFAULT_URL =
      "jdbc:mysql://localhost:3306/db_antrean_klinik"
          + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

  private DatabaseConnection() {
  }

  public static Connection getConnection() throws SQLException {
    String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
    String username = System.getenv().getOrDefault("DB_USERNAME", "klinik_app");
    String password = System.getenv().getOrDefault("DB_PASSWORD", "myklinik123");

    return DriverManager.getConnection(url, username, password);
  }
}
