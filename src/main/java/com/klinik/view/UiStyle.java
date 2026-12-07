package com.klinik.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.Border;

final class UiStyle {
  private UiStyle() {
  }

  static JPanel createContentPanel() {
    JPanel panel = new JPanel(new BorderLayout(12, 12));
    panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    return panel;
  }

  static void addInputPadding(JComponent input) {
    Border currentBorder = input.getBorder();
    Border padding = BorderFactory.createEmptyBorder(3, 6, 3, 6);
    input.setBorder(currentBorder == null
        ? padding
        : BorderFactory.createCompoundBorder(currentBorder, padding));
  }

  static void setButtonMargin(AbstractButton button) {
    button.setMargin(new Insets(5, 9, 5, 9));
  }

  static void styleTable(JTable table) {
    table.setRowHeight(24);
    table.setIntercellSpacing(new Dimension(6, 4));
    table.setFillsViewportHeight(true);
  }
}
