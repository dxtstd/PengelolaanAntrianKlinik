package com.klinik.dao;

import com.klinik.config.DatabaseConnection;
import com.klinik.model.Poli;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PoliDAO {
  public List<Poli> findAll() throws SQLException {
    String sql = "SELECT id_poli, nama_poli, lokasi FROM poli ORDER BY nama_poli";
    List<Poli> poliList = new ArrayList<>();

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {
      while (result.next()) {
        poliList.add(new Poli(
            result.getInt("id_poli"),
            result.getString("nama_poli"),
            result.getString("lokasi")
        ));
      }
    }

    return poliList;
  }
}
