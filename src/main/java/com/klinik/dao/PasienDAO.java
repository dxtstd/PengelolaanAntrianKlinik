package com.klinik.dao;

import com.klinik.config.DatabaseConnection;
import com.klinik.model.Pasien;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PasienDAO {
  public Pasien save(Pasien pasien) throws SQLException {
    String sql = """
        INSERT INTO pasien (nama_pasien, umur, jenis_kelamin, no_telepon, alamat)
        VALUES (?, ?, ?, ?, ?)
        """;

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(
             sql,
             Statement.RETURN_GENERATED_KEYS
         )) {
      statement.setString(1, pasien.getNamaPasien());
      statement.setInt(2, pasien.getUmur());
      statement.setString(3, pasien.getJenisKelamin());
      statement.setString(4, pasien.getNoTelepon());
      statement.setString(5, pasien.getAlamat());
      statement.executeUpdate();

      try (ResultSet keys = statement.getGeneratedKeys()) {
        if (keys.next()) {
          pasien.setIdPasien(keys.getInt(1));
          return pasien;
        }
      }
    }

    throw new SQLException("Pasien tersimpan, tetapi ID pasien tidak berhasil dibaca.");
  }

  public Pasien findById(int idPasien) throws SQLException {
    String sql = """
        SELECT id_pasien, nama_pasien, umur, jenis_kelamin, no_telepon, alamat
        FROM pasien
        WHERE id_pasien = ?
        """;

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setInt(1, idPasien);

      try (ResultSet result = statement.executeQuery()) {
        if (result.next()) {
          return mapPasien(result);
        }
      }
    }

    return null;
  }

  public List<Pasien> searchByName(String nama) throws SQLException {
    String sql = """
        SELECT id_pasien, nama_pasien, umur, jenis_kelamin, no_telepon, alamat
        FROM pasien
        WHERE nama_pasien LIKE ?
        ORDER BY nama_pasien
        """;
    List<Pasien> pasienList = new ArrayList<>();

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, "%" + nama + "%");

      try (ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          pasienList.add(mapPasien(result));
        }
      }
    }

    return pasienList;
  }

  private Pasien mapPasien(ResultSet result) throws SQLException {
    return new Pasien(
        result.getInt("id_pasien"),
        result.getString("nama_pasien"),
        result.getInt("umur"),
        result.getString("jenis_kelamin"),
        result.getString("no_telepon"),
        result.getString("alamat")
    );
  }
}
