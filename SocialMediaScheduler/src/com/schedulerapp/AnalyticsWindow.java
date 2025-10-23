package com.schedulerapp;


import javax.swing.*;
import java.awt.*;


public class AnalyticsWindow {
    private final JDialog dialog;


    public AnalyticsWindow(JFrame owner) {
        dialog = new JDialog(owner, "Analytics", true);
        dialog.setSize(360, 240);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout(8,8));


        JPanel p = new JPanel(new GridLayout(4,1,6,6));
        p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));


        JLabel totalScheduled = new JLabel();
        JLabel totalPublished = new JLabel();
        JLabel totalDeleted = new JLabel();
        JLabel note = new JLabel("Analytics are live (counts reflect current state).", SwingConstants.CENTER);


        totalScheduled.setFont(totalScheduled.getFont().deriveFont(Font.BOLD, 14f));
        totalPublished.setFont(totalPublished.getFont().deriveFont(Font.BOLD, 14f));
        totalDeleted.setFont(totalDeleted.getFont().deriveFont(Font.BOLD, 14f));


        p.add(totalScheduled);
        p.add(totalPublished);
        p.add(totalDeleted);
        p.add(note);


// populate values using SchedulerWindow's public stats
        totalScheduled.setText("Total Scheduled: " + SchedulerWindow.getScheduledCount());
        totalPublished.setText("Total Published: " + SchedulerWindow.getPublishedCount());
        totalDeleted.setText("Total Deleted: " + SchedulerWindow.getDeletedCount());


        dialog.add(p, BorderLayout.CENTER);


        JButton close = new JButton("Close");
        close.addActionListener(e -> dialog.dispose());
        dialog.add(close, BorderLayout.SOUTH);


        ThemeManager.applyThemeTo(dialog.getContentPane());
        dialog.setVisible(true);
    }
}