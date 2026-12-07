package com.klinik.view;

import com.klinik.dao.AntreanDAO;
import com.klinik.model.Petugas;
import com.klinik.util.Session;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class DashboardFrame extends JFrame {
  private final JLabel queueCountLabel = new JLabel("Antrean hari ini: -", SwingConstants.CENTER);

  public DashboardFrame() {
    Petugas petugas = Session.getPetugasAktif();
    if (petugas == null) {
      throw new IllegalStateException("Tidak ada petugas yang sedang login.");
    }

    setTitle("Dashboard - Antrean Klinik");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(520, 300);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout(12, 12));

    JLabel welcomeLabel = new JLabel(
        "Selamat datang, " + petugas.getNamaPetugas(),
        SwingConstants.CENTER
    );
    add(welcomeLabel, BorderLayout.NORTH);

    JPanel center = new JPanel(new GridLayout(3, 1, 8, 8));
    center.add(queueCountLabel);

    JButton antreanButton = new JButton("Pendaftaran dan Antrean");
    JButton laporanButton = new JButton("Laporan Riwayat Selesai");
    center.add(antreanButton);
    center.add(laporanButton);
    add(center, BorderLayout.CENTER);

    JButton logoutButton = new JButton("Logout");
    add(logoutButton, BorderLayout.SOUTH);

    antreanButton.addActionListener(event -> openAntrean());
    laporanButton.addActionListener(event -> openLaporan());
    logoutButton.addActionListener(event -> logout());
    refreshCount();
  }

  public void refreshCount() {
    try {
      int count = new AntreanDAO().countToday();
      queueCountLabel.setText("Jumlah antrean hari ini: " + count);
    } catch (SQLException exception) {
      queueCountLabel.setText("Jumlah antrean hari ini: tidak tersedia");
      JOptionPane.showMessageDialog(
          this,
          "Gagal memuat jumlah antrean.\n" + exception.getMessage(),
          "Kesalahan database",
          JOptionPane.ERROR_MESSAGE
      );
    }
  }

  private void openAntrean() {
    setVisible(false);
    new AntreanFrame(this).setVisible(true);
  }

  private void openLaporan() {
    setVisible(false);
    new LaporanFrame(this).setVisible(true);
  }

  private void logout() {
    Session.logout();
    dispose();
    new LoginFrame().setVisible(true);
  }
}
