package com.deped.registration;

import com.deped.registration.ui.MainWindow;
import com.deped.registration.util.DatabaseConfig;

import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Customize some UI defaults
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TabbedPane.selected", new Color(200, 220, 255));

        // Show splash
        JDialog splash = showSplash();

        // Initialize database in background
        SwingWorker<Boolean, String> worker = new SwingWorker<>() {
            protected Boolean doInBackground() throws Exception {
                publish("Loading MySQL connector...");
                Class.forName("com.mysql.cj.jdbc.Driver");

                publish("Connecting to MySQL (XAMPP)...");
                publish("Creating database if not exists...");
                DatabaseConfig.initializeDatabase();

                publish("Loading application...");
                return true;
            }

            protected void process(java.util.List<String> chunks) {
                // Status messages handled by splash
            }

            protected void done() {
                splash.dispose();
                try {
                    boolean ok = get();
                    if (ok) {
                        MainWindow win = new MainWindow();
                        win.setVisible(true);
                    }
                } catch (Exception e) {
                    String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
                    JOptionPane.showMessageDialog(null,
                            "Failed to connect to database.\n\n" +
                            "Please ensure:\n" +
                            "  1. XAMPP is running\n" +
                            "  2. MySQL service is started in XAMPP Control Panel\n" +
                            "  3. MySQL is accessible on port 3306\n\n" +
                            "Error: " + msg,
                            "Database Connection Error",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                }
            }
        };
        worker.execute();
    }

    private static JDialog showSplash() {
        JDialog dlg = new JDialog((Frame) null, "Loading...", false);
        dlg.setUndecorated(true);
        dlg.setSize(420, 220);
        dlg.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(new Color(20, 80, 170));
        panel.setBorder(BorderFactory.createLineBorder(new Color(200, 160, 0), 3));

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        header.setOpaque(false);
        JLabel title = new JLabel("DepEd Basic Education");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Early Registration System");
        sub.setFont(new Font("Arial", Font.ITALIC, 13));
        sub.setForeground(new Color(180, 220, 255));
        header.add(title);
        panel.add(header, BorderLayout.NORTH);

        JPanel mid = new JPanel(new GridLayout(3, 1, 0, 5));
        mid.setOpaque(false);
        mid.setBorder(new javax.swing.border.EmptyBorder(0, 30, 10, 30));

        JLabel loading = new JLabel("Initializing system...", SwingConstants.CENTER);
        loading.setFont(new Font("Arial", Font.PLAIN, 11));
        loading.setForeground(new Color(200, 230, 255));
        mid.add(sub);
        mid.add(loading);

        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);
        progress.setBackground(new Color(10, 50, 120));
        progress.setForeground(new Color(200, 160, 0));
        mid.add(progress);
        panel.add(mid, BorderLayout.CENTER);

        JLabel footer = new JLabel("Kagawaran ng Edukasyon – Republika ng Pilipinas", SwingConstants.CENTER);
        footer.setFont(new Font("Arial", Font.ITALIC, 9));
        footer.setForeground(new Color(150, 190, 255));
        footer.setBorder(new javax.swing.border.EmptyBorder(0, 0, 12, 0));
        panel.add(footer, BorderLayout.SOUTH);

        dlg.add(panel);
        dlg.setVisible(true);
        return dlg;
    }
}
