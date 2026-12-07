package com.klinik.view;

import com.klinik.dao.AntreanDAO;
import com.klinik.model.Petugas;
import com.klinik.util.Session;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.BorderFactory;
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
    setSize(560, 340);
    setLocationRelativeTo(null);

    JLabel welcomeLabel = new JLabel(
        "Selamat datang, " + petugas.getNamaPetugas(),
        SwingConstants.CENTER
    );
    welcomeLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));
    queueCountLabel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Ringkasan"),
        BorderFactory.createEmptyBorder(10, 8, 10, 8)
    ));

    JPanel center = new JPanel(new GridBagLayout());
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.anchor = GridBagConstraints.CENTER;
    constraints.insets = new Insets(6, 4, 6, 4);
    constraints.gridy = 0;
    center.add(queueCountLabel, constraints);

    JButton antreanButton = new JButton("Pendaftaran dan Antrean");
    JButton laporanButton = new JButton("Laporan Riwayat Selesai");
    JButton logoutButton = new JButton("Logout");
    UiStyle.setButtonMargin(antreanButton);
    UiStyle.setButtonMargin(laporanButton);
    UiStyle.setButtonMargin(logoutButton);
    constraints.gridy = 1;
    center.add(antreanButton, constraints);
    constraints.gridy = 2;
    center.add(laporanButton, constraints);

    JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
    footer.add(logoutButton);

    JPanel content = UiStyle.createContentPanel();
    content.add(welcomeLabel, BorderLayout.NORTH);
    content.add(center, BorderLayout.CENTER);
    content.add(footer, BorderLayout.SOUTH);
    setContentPane(content);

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
