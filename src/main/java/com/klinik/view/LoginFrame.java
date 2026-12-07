package com.klinik.view;

import com.klinik.dao.PetugasDAO;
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
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {
  private final JTextField usernameField = new JTextField(18);
  private final JPasswordField passwordField = new JPasswordField(18);
  private final PetugasDAO petugasDAO = new PetugasDAO();

  public LoginFrame() {
    setTitle("Login - Antrean Klinik");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(380, 220);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout(12, 12));

    JLabel title = new JLabel("Aplikasi Pengelolaan Antrean Klinik", SwingConstants.CENTER);
    add(title, BorderLayout.NORTH);

    JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
    form.add(new JLabel("Username"));
    form.add(usernameField);
    form.add(new JLabel("Password"));
    form.add(passwordField);
    add(form, BorderLayout.CENTER);

    JButton loginButton = new JButton("Login");
    JButton exitButton = new JButton("Keluar");
    JPanel buttons = new JPanel();
    buttons.add(loginButton);
    buttons.add(exitButton);
    add(buttons, BorderLayout.SOUTH);

    loginButton.addActionListener(event -> login());
    passwordField.addActionListener(event -> login());
    exitButton.addActionListener(event -> System.exit(0));
  }

  private void login() {
    String username = usernameField.getText().trim();
    String password = new String(passwordField.getPassword());

    if (username.isEmpty() || password.isEmpty()) {
      JOptionPane.showMessageDialog(
          this,
          "Username dan password harus diisi.",
          "Input belum lengkap",
          JOptionPane.WARNING_MESSAGE
      );
      return;
    }

    try {
      Petugas petugas = petugasDAO.login(username, password);
      if (petugas == null) {
        JOptionPane.showMessageDialog(
            this,
            "Username atau password salah.",
            "Login gagal",
            JOptionPane.ERROR_MESSAGE
        );
        passwordField.setText("");
        return;
      }

      Session.setPetugasAktif(petugas);
      new DashboardFrame().setVisible(true);
      dispose();
    } catch (SQLException exception) {
      JOptionPane.showMessageDialog(
          this,
          "Tidak dapat menghubungi database.\n" + exception.getMessage(),
          "Kesalahan database",
          JOptionPane.ERROR_MESSAGE
      );
    }
  }
}
