package com.schedulerapp;

import javax.swing.*;
import java.awt.*;

public class LoginWindow {
    private final JFrame frame;
    private final JTextField userField;
    private final JPasswordField passField;
    private final JLabel status;

    public LoginWindow() {
        frame = new JFrame("Login - Social Media Scheduler");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(360, 220);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(8, 8));

        // --- Center panel for input fields ---
        JPanel center = new JPanel(new GridLayout(2, 2, 8, 8));
        center.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        center.add(new JLabel("Username:"));
        userField = new JTextField();
        center.add(userField);

        center.add(new JLabel("Password:"));
        passField = new JPasswordField();
        center.add(passField);

        frame.add(center, BorderLayout.CENTER);

        // --- Bottom panel with login button and status ---
        JPanel bottom = new JPanel(new BorderLayout());
        status = new JLabel("Please enter your credentials.", SwingConstants.CENTER);
        JButton loginBtn = new JButton("Login");
        bottom.add(status, BorderLayout.CENTER);
        bottom.add(loginBtn, BorderLayout.SOUTH);
        frame.add(bottom, BorderLayout.SOUTH);

        // --- Actions ---
        loginBtn.addActionListener(e -> attemptLogin());
        passField.addActionListener(e -> attemptLogin());

        // --- Apply theme ---
        ThemeManager.applyThemeTo(frame.getContentPane());
        frame.setVisible(true);
    }

    private void attemptLogin() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword()).trim();

        // Simple validation (you can extend this later with a DB or file check)
        if (!user.isEmpty() && !pass.isEmpty()) {
            frame.dispose();
            SwingUtilities.invokeLater(() -> new SchedulerWindow());
        } else {
            status.setText("Please enter both username and password.");
        }
    }
}
