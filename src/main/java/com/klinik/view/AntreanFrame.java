package com.klinik.view;

import com.klinik.dao.AntreanDAO;
import com.klinik.dao.DokterDAO;
import com.klinik.dao.PasienDAO;
import com.klinik.dao.PoliDAO;
import com.klinik.model.Antrean;
import com.klinik.model.Dokter;
import com.klinik.model.Pasien;
import com.klinik.model.Petugas;
import com.klinik.model.Poli;
import com.klinik.util.Session;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class AntreanFrame extends JFrame {
  private final DashboardFrame dashboard;
  private final PasienDAO pasienDAO = new PasienDAO();
  private final PoliDAO poliDAO = new PoliDAO();
  private final DokterDAO dokterDAO = new DokterDAO();
  private final AntreanDAO antreanDAO = new AntreanDAO();
  private final JTextField namaField = new JTextField();
  private final JTextField umurField = new JTextField();
  private final JComboBox<String> genderCombo =
      new JComboBox<>(new String[] {"Laki-laki", "Perempuan"});
  private final JTextField teleponField = new JTextField();
  private final JTextField alamatField = new JTextField();
  private final JComboBox<Poli> poliCombo = new JComboBox<>();
  private final JComboBox<Dokter> dokterCombo = new JComboBox<>();
  private final DefaultTableModel tableModel = new DefaultTableModel(
      new Object[] {"ID", "Nomor", "Nama Pasien", "Poli", "Dokter", "Tanggal", "Status"},
      0
  ) {
    @Override
    public boolean isCellEditable(int row, int column) {
      return false;
    }
  };
  private final JTable antreanTable = new JTable(tableModel);
  private List<Antrean> antreanHariIni = new ArrayList<>();

  public AntreanFrame(DashboardFrame dashboard) {
    this.dashboard = dashboard;
    setTitle("Pendaftaran dan Antrean");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setMinimumSize(new Dimension(950, 560));
    setSize(1100, 620);
    setLocationRelativeTo(dashboard);
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosed(WindowEvent event) {
        dashboard.refreshCount();
        dashboard.setVisible(true);
      }
    });

    JPanel formPanel = createFormPanel();
    JPanel queuePanel = createQueuePanel();
    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, queuePanel);
    splitPane.setResizeWeight(0.35);

    JPanel contentPanel = UiStyle.createContentPanel();
    contentPanel.add(splitPane, BorderLayout.CENTER);
    setContentPane(contentPanel);

    poliCombo.addActionListener(event -> loadDokter());
    loadPoli();
    loadAntreanHariIni();
  }

  private JPanel createFormPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Pendaftaran Pasien"),
        BorderFactory.createEmptyBorder(8, 10, 10, 10)
    ));

    UiStyle.addInputPadding(namaField);
    UiStyle.addInputPadding(umurField);
    UiStyle.addInputPadding(genderCombo);
    UiStyle.addInputPadding(teleponField);
    UiStyle.addInputPadding(alamatField);
    UiStyle.addInputPadding(poliCombo);
    UiStyle.addInputPadding(dokterCombo);

    addFormRow(panel, "Nama", namaField, 0);
    addFormRow(panel, "Umur", umurField, 1);
    addFormRow(panel, "Jenis Kelamin", genderCombo, 2);
    addFormRow(panel, "No. Telepon", teleponField, 3);
    addFormRow(panel, "Alamat", alamatField, 4);
    addFormRow(panel, "Poli Tujuan", poliCombo, 5);
    addFormRow(panel, "Dokter", dokterCombo, 6);

    JButton saveButton = new JButton("Simpan dan Ambil Antrean");
    UiStyle.setButtonMargin(saveButton);
    GridBagConstraints buttonConstraints = new GridBagConstraints();
    buttonConstraints.gridx = 1;
    buttonConstraints.gridy = 7;
    buttonConstraints.anchor = GridBagConstraints.LINE_END;
    buttonConstraints.insets = new Insets(12, 4, 4, 4);
    panel.add(saveButton, buttonConstraints);
    saveButton.addActionListener(event -> savePatientAndQueue());
    return panel;
  }

  private void addFormRow(JPanel panel, String label, JComponent input, int row) {
    GridBagConstraints labelConstraints = new GridBagConstraints();
    labelConstraints.gridx = 0;
    labelConstraints.gridy = row;
    labelConstraints.anchor = GridBagConstraints.LINE_START;
    labelConstraints.insets = new Insets(6, 4, 6, 10);
    panel.add(new JLabel(label), labelConstraints);

    GridBagConstraints inputConstraints = new GridBagConstraints();
    inputConstraints.gridx = 1;
    inputConstraints.gridy = row;
    inputConstraints.weightx = 1;
    inputConstraints.fill = GridBagConstraints.HORIZONTAL;
    inputConstraints.insets = new Insets(4, 4, 4, 4);
    panel.add(input, inputConstraints);
  }

  private JPanel createQueuePanel() {
    JPanel panel = new JPanel(new BorderLayout(8, 8));
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Daftar Antrean Hari Ini"),
        BorderFactory.createEmptyBorder(8, 8, 8, 8)
    ));

    antreanTable.setAutoCreateRowSorter(true);
    UiStyle.styleTable(antreanTable);
    antreanTable.getColumnModel().getColumn(0).setMinWidth(0);
    antreanTable.getColumnModel().getColumn(0).setMaxWidth(0);
    antreanTable.getColumnModel().getColumn(0).setPreferredWidth(0);
    panel.add(new JScrollPane(antreanTable), BorderLayout.CENTER);

    JButton refreshButton = new JButton("Muat Ulang");
    JButton calledButton = new JButton("Tandai Dipanggil");
    JButton doneButton = new JButton("Tandai Selesai");
    JButton printButton = new JButton("Cetak Bukti");
    UiStyle.setButtonMargin(refreshButton);
    UiStyle.setButtonMargin(calledButton);
    UiStyle.setButtonMargin(doneButton);
    UiStyle.setButtonMargin(printButton);
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
    buttons.add(refreshButton);
    buttons.add(calledButton);
    buttons.add(doneButton);
    buttons.add(printButton);
    panel.add(buttons, BorderLayout.SOUTH);

    refreshButton.addActionListener(event -> loadAntreanHariIni());
    calledButton.addActionListener(event -> updateSelectedStatus("Dipanggil"));
    doneButton.addActionListener(event -> updateSelectedStatus("Selesai"));
    printButton.addActionListener(event -> showTicket());
    return panel;
  }

  private void loadPoli() {
    try {
      for (Poli poli : poliDAO.findAll()) {
        poliCombo.addItem(poli);
      }
      if (poliCombo.getItemCount() == 0) {
        showDatabaseError("Belum ada data poli di database.", null);
      }
    } catch (SQLException exception) {
      showDatabaseError("Gagal memuat daftar poli.", exception);
    }
  }

  private void loadDokter() {
    dokterCombo.removeAllItems();
    Poli poli = (Poli) poliCombo.getSelectedItem();
    if (poli == null) {
      return;
    }

    try {
      for (Dokter dokter : dokterDAO.findByPoli(poli.getIdPoli())) {
        dokterCombo.addItem(dokter);
      }
    } catch (SQLException exception) {
      showDatabaseError("Gagal memuat daftar dokter.", exception);
    }
  }

  private void savePatientAndQueue() {
    String nama = namaField.getText().trim();
    String umurText = umurField.getText().trim();
    String telepon = teleponField.getText().trim();
    String alamat = alamatField.getText().trim();
    Poli poli = (Poli) poliCombo.getSelectedItem();
    Dokter dokter = (Dokter) dokterCombo.getSelectedItem();

    if (nama.isEmpty() || umurText.isEmpty() || telepon.isEmpty() || alamat.isEmpty()) {
      showValidationMessage("Semua data pasien harus diisi.");
      return;
    }
    if (poli == null || dokter == null) {
      showValidationMessage("Pilih poli dan dokter terlebih dahulu.");
      return;
    }

    int umur;
    try {
      umur = Integer.parseInt(umurText);
      if (umur < 0 || umur > 150) {
        showValidationMessage("Umur harus berupa angka antara 0 sampai 150.");
        return;
      }
    } catch (NumberFormatException exception) {
      showValidationMessage("Umur harus diisi dengan angka.");
      return;
    }

    Petugas petugas = Session.getPetugasAktif();
    if (petugas == null) {
      showValidationMessage("Sesi petugas telah berakhir. Silakan login kembali.");
      return;
    }

    Pasien pasien = new Pasien(
        0,
        nama,
        umur,
        (String) genderCombo.getSelectedItem(),
        telepon,
        alamat
    );

    try {
      pasienDAO.save(pasien);
      Antrean antrean = antreanDAO.create(pasien, dokter, petugas);
      clearForm();
      loadAntreanHariIni();
      new BuktiAntreanDialog(this, antrean).setVisible(true);
    } catch (SQLException exception) {
      showDatabaseError(
          "Gagal menyimpan pasien atau membuat antrean. Pastikan database sudah siap.",
          exception
      );
    }
  }

  private void loadAntreanHariIni() {
    try {
      antreanHariIni = antreanDAO.findToday();
      tableModel.setRowCount(0);
      for (Antrean antrean : antreanHariIni) {
        tableModel.addRow(new Object[] {
            antrean.getIdAntrean(),
            antrean.getNomorAntrean(),
            antrean.getPasien().getNamaPasien(),
            antrean.getDokter().getPoli().getNamaPoli(),
            antrean.getDokter().getNamaDokter(),
            antrean.getTanggalAntrean(),
            antrean.getStatus()
        });
      }
    } catch (SQLException exception) {
      showDatabaseError("Gagal memuat daftar antrean hari ini.", exception);
    }
  }

  private void updateSelectedStatus(String status) {
    int selectedRow = antreanTable.getSelectedRow();
    if (selectedRow < 0) {
      showValidationMessage("Pilih antrean pada tabel terlebih dahulu.");
      return;
    }

    int modelRow = antreanTable.convertRowIndexToModel(selectedRow);
    int idAntrean = (int) tableModel.getValueAt(modelRow, 0);

    try {
      if (!antreanDAO.updateStatus(idAntrean, status)) {
        showValidationMessage("Antrean tidak ditemukan atau status tidak berubah.");
        return;
      }
      loadAntreanHariIni();
    } catch (SQLException exception) {
      showDatabaseError("Gagal mengubah status antrean.", exception);
    }
  }

  private void showTicket() {
    int selectedRow = antreanTable.getSelectedRow();
    if (selectedRow < 0) {
      showValidationMessage("Pilih antrean yang akan dicetak.");
      return;
    }

    int modelRow = antreanTable.convertRowIndexToModel(selectedRow);
    int idAntrean = (int) tableModel.getValueAt(modelRow, 0);
    for (Antrean antrean : antreanHariIni) {
      if (antrean.getIdAntrean() == idAntrean) {
        new BuktiAntreanDialog(this, antrean).setVisible(true);
        return;
      }
    }
    showValidationMessage("Data antrean tidak ditemukan. Muat ulang tabel.");
  }

  private void clearForm() {
    namaField.setText("");
    umurField.setText("");
    teleponField.setText("");
    alamatField.setText("");
    namaField.requestFocusInWindow();
  }

  private void showValidationMessage(String message) {
    JOptionPane.showMessageDialog(this, message, "Periksa input", JOptionPane.WARNING_MESSAGE);
  }

  private void showDatabaseError(String message, SQLException exception) {
    String detail = exception == null ? "" : "\n" + exception.getMessage();
    JOptionPane.showMessageDialog(
        this,
        message + detail,
        "Kesalahan database",
        JOptionPane.ERROR_MESSAGE
    );
  }
}
