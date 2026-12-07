package com.klinik.view;

import com.klinik.model.Antrean;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.print.PrinterException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class BuktiAntreanDialog extends JDialog {
  private final JEditorPane ticketPane = new JEditorPane();

  public BuktiAntreanDialog(Component parent, Antrean antrean) {
    super(javax.swing.SwingUtilities.getWindowAncestor(parent), "Bukti Antrean");
    setModal(true);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    setLayout(new BorderLayout(8, 8));
    setSize(new Dimension(380, 420));
    setLocationRelativeTo(parent);

    ticketPane.setContentType("text/html");
    ticketPane.setEditable(false);
    ticketPane.setText(createTicketHtml(antrean));
    add(new JScrollPane(ticketPane), BorderLayout.CENTER);

    JButton printButton = new JButton("Cetak");
    JButton closeButton = new JButton("Tutup");
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttons.add(printButton);
    buttons.add(closeButton);
    add(buttons, BorderLayout.SOUTH);

    printButton.addActionListener(event -> printTicket());
    closeButton.addActionListener(event -> dispose());
  }

  private String createTicketHtml(Antrean antrean) {
    return "<html><body style='font-family:sans-serif;text-align:center;padding:20px'>"
        + "<h2>BUKTI ANTREAN KLINIK</h2>"
        + "<hr>"
        + "<p>Nomor Antrean</p>"
        + "<h1>" + antrean.getNomorAntrean() + "</h1>"
        + "<p><b>Pasien:</b> " + escapeHtml(antrean.getPasien().getNamaPasien()) + "</p>"
        + "<p><b>Poli:</b> " + escapeHtml(antrean.getDokter().getPoli().getNamaPoli()) + "</p>"
        + "<p><b>Dokter:</b> " + escapeHtml(antrean.getDokter().getNamaDokter()) + "</p>"
        + "<p><b>Tanggal:</b> " + antrean.getTanggalAntrean() + "</p>"
        + "<p><b>Status:</b> " + escapeHtml(antrean.getStatus()) + "</p>"
        + "<hr><p>Harap menunggu hingga nomor Anda dipanggil.</p>"
        + "</body></html>";
  }

  private String escapeHtml(String text) {
    return text.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;");
  }

  private void printTicket() {
    try {
      ticketPane.print();
    } catch (PrinterException exception) {
      JOptionPane.showMessageDialog(
          this,
          "Gagal mencetak bukti antrean.\n" + exception.getMessage(),
          "Kesalahan cetak",
          JOptionPane.ERROR_MESSAGE
      );
    }
  }
}
