package com.klinik.view;

import com.klinik.dao.AntreanDAO;
import com.klinik.dao.PoliDAO;
import com.klinik.model.Antrean;
import com.klinik.model.Poli;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class LaporanFrame extends JFrame {
  private final AntreanDAO antreanDAO = new AntreanDAO();
  private final PoliDAO poliDAO = new PoliDAO();
  private final JTextField dateField = new JTextField(10);
  private final JComboBox<Object> poliCombo = new JComboBox<>();
  private final DefaultTableModel tableModel = new DefaultTableModel(
      new Object[] {"ID", "Tanggal", "Nomor", "Nama Pasien", "Poli", "Dokter", "Petugas", "Status"},
      0
  ) {
    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }
  };
  private final JTable reportTable = new JTable(tableModel);

  public LaporanFrame(DashboardFrame dashboard) {
    setTitle("Laporan Antrean Selesai");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setSize(1000, 560);
    setLocationRelativeTo(dashboard);
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosed(WindowEvent event) {
        dashboard.refreshCount();
        dashboard.setVisible(true);
      }
    });

    JPanel content = UiStyle.createContentPanel();
    content.add(createFilterPanel(), BorderLayout.NORTH);
    reportTable.setAutoCreateRowSorter(true);
    UiStyle.styleTable(reportTable);
    reportTable.getColumnModel().getColumn(0).setMinWidth(0);
    reportTable.getColumnModel().getColumn(0).setMaxWidth(0);
    reportTable.getColumnModel().getColumn(0).setPreferredWidth(0);
    reportTable.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
    content.add(new JScrollPane(reportTable), BorderLayout.CENTER);

    JButton printButton = new JButton("Cetak Laporan");
    UiStyle.setButtonMargin(printButton);
    JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
    bottomPanel.add(printButton);
    content.add(bottomPanel, BorderLayout.SOUTH);
    setContentPane(content);
    printButton.addActionListener(event -> printReport());

    loadPoli();
    loadReport();
  }

  private JPanel createFilterPanel() {
    JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Filter Laporan"),
        BorderFactory.createEmptyBorder(4, 6, 4, 6)
    ));
    UiStyle.addInputPadding(dateField);
    UiStyle.addInputPadding(poliCombo);
    panel.add(new JLabel("Tanggal (yyyy-MM-dd, kosong = semua):"));
    panel.add(dateField);
    panel.add(new JLabel("Poli:"));
    panel.add(poliCombo);

    JButton filterButton = new JButton("Tampilkan");
    UiStyle.setButtonMargin(filterButton);
    panel.add(filterButton);
    filterButton.addActionListener(event -> loadReport());
    dateField.addActionListener(event -> loadReport());
    return panel;
  }

  private void loadPoli() {
    poliCombo.addItem("Semua Poli");
    try {
      for (Poli poli : poliDAO.findAll()) {
        poliCombo.addItem(poli);
      }
    } catch (SQLException exception) {
      showDatabaseError("Gagal memuat daftar poli.", exception);
    }
  }

  private void loadReport() {
    LocalDate tanggal = null;
    String tanggalText = dateField.getText().trim();
    if (!tanggalText.isEmpty()) {
      try {
        tanggal = LocalDate.parse(tanggalText);
      } catch (DateTimeParseException exception) {
        JOptionPane.showMessageDialog(
            this,
            "Format tanggal harus yyyy-MM-dd, contoh: 2026-12-08.",
            "Format tanggal salah",
            JOptionPane.WARNING_MESSAGE
        );
        return;
      }
    }

    Object pilihanPoli = poliCombo.getSelectedItem();
    Integer idPoli = pilihanPoli instanceof Poli
        ? ((Poli) pilihanPoli).getIdPoli()
        : null;

    try {
      tableModel.setRowCount(0);
      for (Antrean antrean : antreanDAO.findCompleted(tanggal, idPoli)) {
        tableModel.addRow(new Object[] {
            antrean.getIdAntrean(),
            antrean.getTanggalAntrean(),
            antrean.getNomorAntrean(),
            antrean.getPasien().getNamaPasien(),
            antrean.getDokter().getPoli().getNamaPoli(),
            antrean.getDokter().getNamaDokter(),
            antrean.getPetugas().getNamaPetugas(),
            antrean.getStatus()
        });
      }
    } catch (SQLException exception) {
      showDatabaseError("Gagal memuat laporan antrean.", exception);
    }
  }

  private void printReport() {
    try {
      reportTable.print(
          JTable.PrintMode.FIT_WIDTH,
          new java.text.MessageFormat("Laporan Riwayat Antrean Selesai"),
          new java.text.MessageFormat("Halaman {0}")
      );
    } catch (PrinterException exception) {
      showDatabaseError("Gagal mencetak laporan.", exception);
    }
  }

  private void showDatabaseError(String message, Exception exception) {
    JOptionPane.showMessageDialog(
        this,
        message + "\n" + exception.getMessage(),
        "Kesalahan",
        JOptionPane.ERROR_MESSAGE
    );
  }
}
