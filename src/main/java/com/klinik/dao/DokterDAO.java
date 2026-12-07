package com.klinik.dao;

import com.klinik.config.DatabaseConnection;
import com.klinik.model.Dokter;
import com.klinik.model.Poli;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DokterDAO {
  private static final String SELECT_DOKTER =
      "SELECT d.id_dokter, d.nama_dokter, d.spesialisasi, "
          + "p.id_poli, p.nama_poli, p.lokasi "
          + "FROM dokter d JOIN poli p ON d.id_poli = p.id_poli ";

  public List<Dokter> findAll() throws SQLException {
    String sql = SELECT_DOKTER + "ORDER BY d.nama_dokter";
    return findByQuery(sql, null);
  }

  public List<Dokter> findByPoli(int idPoli) throws SQLException {
    String sql = SELECT_DOKTER + "WHERE p.id_poli = ? ORDER BY d.nama_dokter";
    return findByQuery(sql, idPoli);
  }

  private List<Dokter> findByQuery(String sql, Integer idPoli) throws SQLException {
    List<Dokter> dokterList = new ArrayList<>();

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      if (idPoli != null) {
        statement.setInt(1, idPoli);
      }

      try (ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          Poli poli = new Poli(
              result.getInt("id_poli"),
              result.getString("nama_poli"),
              result.getString("lokasi")
          );
          dokterList.add(new Dokter(
              result.getInt("id_dokter"),
              poli,
              result.getString("nama_dokter"),
              result.getString("spesialisasi")
          ));
        }
      }
    }

    return dokterList;
  }
}
