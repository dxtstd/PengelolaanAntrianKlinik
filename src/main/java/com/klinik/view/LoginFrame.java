package com.klinik.view;

import com.klinik.dao.PetugasDAO;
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
    setSize(420, 270);
    setLocationRelativeTo(null);

    JLabel title = new JLabel("Aplikasi Pengelolaan Antrean Klinik", SwingConstants.CENTER);
    title.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));

    UiStyle.addInputPadding(usernameField);
    UiStyle.addInputPadding(passwordField);
    JPanel form = createFormPanel();

    JButton loginButton = new JButton("Login");
    JButton exitButton = new JButton("Keluar");
    UiStyle.setButtonMargin(loginButton);
    UiStyle.setButtonMargin(exitButton);
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
    buttons.add(loginButton);
    buttons.add(exitButton);

    JPanel content = UiStyle.createContentPanel();
    content.add(title, BorderLayout.NORTH);
    content.add(form, BorderLayout.CENTER);
    content.add(buttons, BorderLayout.SOUTH);
    setContentPane(content);

    loginButton.addActionListener(event -> login());
    passwordField.addActionListener(event -> login());
    exitButton.addActionListener(event -> System.exit(0));
    getRootPane().setDefaultButton(loginButton);
  }

  private JPanel createFormPanel() {
    JPanel form = new JPanel(new GridBagLayout());
    GridBagConstraints labelConstraints = new GridBagConstraints();
    labelConstraints.gridx = 0;
    labelConstraints.anchor = GridBagConstraints.LINE_START;
    labelConstraints.insets = new Insets(7, 4, 7, 12);

    GridBagConstraints inputConstraints = new GridBagConstraints();
    inputConstraints.gridx = 1;
    inputConstraints.weightx = 1;
    inputConstraints.fill = GridBagConstraints.HORIZONTAL;
    inputConstraints.insets = new Insets(5, 4, 5, 4);

    labelConstraints.gridy = 0;
    inputConstraints.gridy = 0;
    form.add(new JLabel("Username"), labelConstraints);
    form.add(usernameField, inputConstraints);

    labelConstraints.gridy = 1;
    inputConstraints.gridy = 1;
    form.add(new JLabel("Password"), labelConstraints);
    form.add(passwordField, inputConstraints);

    return form;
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
