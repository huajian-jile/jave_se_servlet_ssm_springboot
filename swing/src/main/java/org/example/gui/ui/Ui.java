package org.example.gui.ui;

import javax.swing.*;
import java.awt.*;

public final class Ui {
    private Ui() {}

    public static JPanel formRow(String label, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        JLabel l = new JLabel(label);
        l.setPreferredSize(new Dimension(80, 24));
        p.add(l, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    public static void error(Component parent, String msg, Exception e) {
        String detail = e == null ? "" : ("\n\n" + e.getClass().getName() + ": " + e.getMessage());
        JOptionPane.showMessageDialog(parent, msg + detail, "错误", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "提示", JOptionPane.INFORMATION_MESSAGE);
    }
}

