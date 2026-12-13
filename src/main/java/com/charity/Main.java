package com.charity;

import com.charity.database.DBConnection;
import com.charity.gui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Entry point of the Charity Management System (GUI only).
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::startGui);
    }

    private static void startGui() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // لو فشل نكمل بالشكل الافتراضي
        }
        com.charity.gui.GuiUtil.configureTheme();

        if (!canConnectToDatabase()) {
            JOptionPane.showMessageDialog(
                    null,
                    "تعذر الاتصال بقاعدة البيانات.\n"
                            + "تأكد من تشغيل MariaDB ومراجعة إعدادات الاتصال.",
                    "خطأ في قاعدة البيانات",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        new MainFrame().setVisible(true);
    }

    private static boolean canConnectToDatabase() {
        try (Connection connection = DBConnection.getConnection()) {
            return connection != null;
        } catch (SQLException e) {
            return false;
        }
    }
}