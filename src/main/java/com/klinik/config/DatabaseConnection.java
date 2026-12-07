package com.klinik.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
  private static final String DEFAULT_URL =
      "jdbc:mysql://172.21.1.5:23306/db_antrean_klinik"
          + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";

  private DatabaseConnection() {
  }

  public static Connection getConnection() throws SQLException {
    String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
    String username = System.getenv().getOrDefault("DB_USERNAME", "root");
    String password = System.getenv().getOrDefault("DB_PASSWORD", "");

    return DriverManager.getConnection(url, username, password);
  }
}
