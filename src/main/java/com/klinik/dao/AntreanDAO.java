package com.klinik.dao;

import com.klinik.config.DatabaseConnection;
import com.klinik.model.Antrean;
import com.klinik.model.Dokter;
import com.klinik.model.Pasien;
import com.klinik.model.Petugas;
import com.klinik.model.Poli;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AntreanDAO {
  private static final String SELECT_ANTREAN =
      "SELECT a.id_antrean, a.nomor_antrean, a.tanggal_antrean, a.status, "
          + "p.id_pasien, p.nama_pasien, p.umur, p.jenis_kelamin, "
          + "p.no_telepon, p.alamat, "
          + "d.id_dokter, d.nama_dokter, d.spesialisasi, "
          + "po.id_poli, po.nama_poli, po.lokasi, "
          + "pt.id_petugas, pt.nama_petugas, pt.username "
          + "FROM antrean a "
          + "JOIN pasien p ON a.id_pasien = p.id_pasien "
          + "JOIN dokter d ON a.id_dokter = d.id_dokter "
          + "JOIN poli po ON d.id_poli = po.id_poli "
          + "JOIN petugas pt ON a.id_petugas = pt.id_petugas ";

  public Antrean create(Pasien pasien, Dokter dokter, Petugas petugas) throws SQLException {
    if (pasien == null || dokter == null || dokter.getPoli() == null || petugas == null) {
      throw new IllegalArgumentException("Pasien, dokter, poli, dan petugas harus tersedia.");
    }

    LocalDate tanggal = LocalDate.now();

    try (Connection connection = DatabaseConnection.getConnection()) {
      connection.setAutoCommit(false);

      try {
        lockPoli(connection, dokter.getPoli().getIdPoli());
        int nomorAntrean = getNomorBerikutnya(
            connection,
            tanggal,
            dokter.getPoli().getIdPoli()
        );
        int idAntrean = insertAntrean(
            connection,
            pasien.getIdPasien(),
            dokter.getIdDokter(),
            petugas.getIdPetugas(),
            nomorAntrean,
            tanggal
        );
        connection.commit();

        return new Antrean(
            idAntrean,
            pasien,
            dokter,
            petugas,
            nomorAntrean,
            tanggal,
            "Menunggu"
        );
      } catch (SQLException | RuntimeException exception) {
        try {
          connection.rollback();
        } catch (SQLException rollbackException) {
          exception.addSuppressed(rollbackException);
        }
        throw exception;
      }
    }
  }

  public List<Antrean> findToday() throws SQLException {
    String sql = SELECT_ANTREAN + "WHERE a.tanggal_antrean = ? ORDER BY a.nomor_antrean";
    return findAntrean(sql, statement -> statement.setDate(1, Date.valueOf(LocalDate.now())));
  }

  public int countToday() throws SQLException {
    String sql = "SELECT COUNT(*) FROM antrean WHERE tanggal_antrean = ?";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setDate(1, Date.valueOf(LocalDate.now()));

      try (ResultSet result = statement.executeQuery()) {
        result.next();
        return result.getInt(1);
      }
    }
  }

  public boolean updateStatus(int idAntrean, String status) throws SQLException {
    if (!"Menunggu".equals(status)
        && !"Dipanggil".equals(status)
        && !"Selesai".equals(status)) {
      throw new IllegalArgumentException("Status harus Menunggu, Dipanggil, atau Selesai.");
    }

    String sql = "UPDATE antrean SET status = ? WHERE id_antrean = ?";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, status);
      statement.setInt(2, idAntrean);
      return statement.executeUpdate() > 0;
    }
  }

  public List<Antrean> findCompleted(LocalDate tanggal, Integer idPoli) throws SQLException {
    StringBuilder sql = new StringBuilder(SELECT_ANTREAN)
        .append("WHERE a.status = 'Selesai' ");

    if (tanggal != null) {
      sql.append("AND a.tanggal_antrean = ? ");
    }
    if (idPoli != null) {
      sql.append("AND po.id_poli = ? ");
    }
    sql.append("ORDER BY a.tanggal_antrean DESC, a.nomor_antrean");

    return findAntrean(sql.toString(), statement -> {
      int parameter = 1;
      if (tanggal != null) {
        statement.setDate(parameter++, Date.valueOf(tanggal));
      }
      if (idPoli != null) {
        statement.setInt(parameter, idPoli);
      }
    });
  }

  private void lockPoli(Connection connection, int idPoli) throws SQLException {
    String sql = "SELECT id_poli FROM poli WHERE id_poli = ? FOR UPDATE";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setInt(1, idPoli);

      try (ResultSet result = statement.executeQuery()) {
        if (!result.next()) {
          throw new SQLException("Poli yang dipilih tidak ditemukan.");
        }
      }
    }
  }

  private int getNomorBerikutnya(
      Connection connection,
      LocalDate tanggal,
      int idPoli
  ) throws SQLException {
    String sql = """
        SELECT COALESCE(MAX(a.nomor_antrean), 0) + 1
        FROM antrean a
        JOIN dokter d ON a.id_dokter = d.id_dokter
        WHERE a.tanggal_antrean = ? AND d.id_poli = ?
        """;

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setDate(1, Date.valueOf(tanggal));
      statement.setInt(2, idPoli);

      try (ResultSet result = statement.executeQuery()) {
        result.next();
        return result.getInt(1);
      }
    }
  }

  private int insertAntrean(
      Connection connection,
      int idPasien,
      int idDokter,
      int idPetugas,
      int nomorAntrean,
      LocalDate tanggal
  ) throws SQLException {
    String sql = """
        INSERT INTO antrean
          (id_pasien, id_dokter, id_petugas, nomor_antrean, tanggal_antrean, status)
        VALUES (?, ?, ?, ?, ?, 'Menunggu')
        """;

    try (PreparedStatement statement = connection.prepareStatement(
        sql,
        Statement.RETURN_GENERATED_KEYS
    )) {
      statement.setInt(1, idPasien);
      statement.setInt(2, idDokter);
      statement.setInt(3, idPetugas);
      statement.setInt(4, nomorAntrean);
      statement.setDate(5, Date.valueOf(tanggal));
      statement.executeUpdate();

      try (ResultSet keys = statement.getGeneratedKeys()) {
        if (keys.next()) {
          return keys.getInt(1);
        }
      }
    }

    throw new SQLException("Antrean tersimpan, tetapi ID antrean tidak berhasil dibaca.");
  }

  private List<Antrean> findAntrean(
      String sql,
      StatementParameterSetter parameterSetter
  ) throws SQLException {
    List<Antrean> antreanList = new ArrayList<>();

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      parameterSetter.setParameters(statement);

      try (ResultSet result = statement.executeQuery()) {
        while (result.next()) {
          antreanList.add(mapAntrean(result));
        }
      }
    }

    return antreanList;
  }

  private Antrean mapAntrean(ResultSet result) throws SQLException {
    Pasien pasien = new Pasien(
        result.getInt("id_pasien"),
        result.getString("nama_pasien"),
        result.getInt("umur"),
        result.getString("jenis_kelamin"),
        result.getString("no_telepon"),
        result.getString("alamat")
    );
    Poli poli = new Poli(
        result.getInt("id_poli"),
        result.getString("nama_poli"),
        result.getString("lokasi")
    );
    Dokter dokter = new Dokter(
        result.getInt("id_dokter"),
        poli,
        result.getString("nama_dokter"),
        result.getString("spesialisasi")
    );
    Petugas petugas = new Petugas(
        result.getInt("id_petugas"),
        result.getString("nama_petugas"),
        result.getString("username"),
        null
    );

    return new Antrean(
        result.getInt("id_antrean"),
        pasien,
        dokter,
        petugas,
        result.getInt("nomor_antrean"),
        result.getDate("tanggal_antrean").toLocalDate(),
        result.getString("status")
    );
  }

  @FunctionalInterface
  private interface StatementParameterSetter {
    void setParameters(PreparedStatement statement) throws SQLException;
  }
}
