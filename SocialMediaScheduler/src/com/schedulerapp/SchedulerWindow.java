package com.schedulerapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SchedulerWindow {

    // Shared backend
    public static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(3);
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    public static final Map<Integer, Post> posts = new ConcurrentHashMap<>();
    public static final Map<Integer, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();
    public static final AtomicInteger nextId = new AtomicInteger(1);
    private static final AtomicInteger publishedCount = new AtomicInteger(0);
    private static final AtomicInteger deletedCount = new AtomicInteger(0);

    // GUI fields
    private final JFrame frame;
    private final DefaultTableModel scheduledModel;
    private final DefaultTableModel publishedModel;
    private final JTable scheduledTable;
    private final JTable publishedTable;
    private final JTextArea contentArea;
    private final JTextField timeField;
    private final JComboBox<String> platformBox;
    private final JLabel statusLabel;

    public SchedulerWindow() {
        frame = new JFrame("🕒 Social Media Scheduler - Main");
        frame.setSize(920, 660);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));

        // Top panel with gradient background
        JPanel topPanel = new ThemeManager.GradientPanel();
        topPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel contentLabel = new JLabel("Post Content:");
        contentLabel.setForeground(Color.WHITE);

        contentArea = new JTextArea(3, 32);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane contentScroll = new JScrollPane(contentArea);

        JLabel timeLabel = new JLabel("Scheduled Time (yyyy-MM-dd HH:mm):");
        timeLabel.setForeground(Color.WHITE);
        timeField = new JTextField();

        JLabel platformLabel = new JLabel("Platform:");
        platformLabel.setForeground(Color.WHITE);
        platformBox = new JComboBox<>(new String[]{"Instagram", "X", "LinkedIn", "Facebook"});

        JButton scheduleBtn = new JButton("Schedule Post");
        JButton editBtn = new JButton("Edit Selected");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton analyticsBtn = new JButton("Analytics");
        JToggleButton themeToggle = new JToggleButton("Dark Mode");

        // Style buttons
        ThemeManager.styleButton(scheduleBtn);
        ThemeManager.styleButton(editBtn);
        ThemeManager.styleButton(deleteBtn);
        ThemeManager.styleButton(analyticsBtn);
        ThemeManager.styleToggleButton(themeToggle);

        gbc.gridx = 0; gbc.gridy = 0; topPanel.add(contentLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 3; topPanel.add(contentScroll, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1; topPanel.add(timeLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; topPanel.add(timeField, gbc);

        gbc.gridx = 2; gbc.gridy = 1; topPanel.add(platformLabel, gbc);
        gbc.gridx = 3; gbc.gridy = 1; topPanel.add(platformBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2; topPanel.add(scheduleBtn, gbc);
        gbc.gridx = 1; gbc.gridy = 2; topPanel.add(editBtn, gbc);
        gbc.gridx = 2; gbc.gridy = 2; topPanel.add(deleteBtn, gbc);
        gbc.gridx = 3; gbc.gridy = 2; topPanel.add(analyticsBtn, gbc);
        gbc.gridx = 4; gbc.gridy = 2; topPanel.add(themeToggle, gbc);

        frame.add(topPanel, BorderLayout.NORTH);

        // Scheduled table
        scheduledModel = new DefaultTableModel(new Object[]{"ID", "Time", "Platform", "Content"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        scheduledTable = new JTable(scheduledModel);
        JScrollPane scheduledScroll = new JScrollPane(scheduledTable);
        scheduledScroll.setBorder(BorderFactory.createTitledBorder("Scheduled Posts"));

        // Published table
        publishedModel = new DefaultTableModel(new Object[]{"ID", "Time", "Platform", "Content"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        publishedTable = new JTable(publishedModel);
        JScrollPane publishedScroll = new JScrollPane(publishedTable);
        publishedScroll.setBorder(BorderFactory.createTitledBorder("Published Feed"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scheduledScroll, publishedScroll);
        split.setDividerLocation(320);
        frame.add(split, BorderLayout.CENTER);

        statusLabel = new JLabel("Ready.", SwingConstants.LEFT);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        frame.add(statusLabel, BorderLayout.SOUTH);

        // Actions
        scheduleBtn.addActionListener(e -> scheduleAction());
        editBtn.addActionListener(e -> editAction());
        deleteBtn.addActionListener(e -> deleteAction());
        analyticsBtn.addActionListener(e -> new AnalyticsWindow(frame));
        themeToggle.addItemListener(e -> {
            ThemeManager.darkMode = (e.getStateChange() == ItemEvent.SELECTED);
            ThemeManager.applyThemeTo(frame.getContentPane());
            scheduledTable.setBackground(ThemeManager.getTableBackground());
            scheduledTable.setForeground(ThemeManager.getForeground());
            publishedTable.setBackground(ThemeManager.getTableBackground());
            publishedTable.setForeground(ThemeManager.getForeground());
        });

        scheduledTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) loadSelectedToEditor();
            }
        });

        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                int res = JOptionPane.showConfirmDialog(frame,
                        "Do you want to exit? This stops scheduled tasks.",
                        "Exit?", JOptionPane.YES_NO_OPTION);
                if (res == JOptionPane.YES_OPTION) shutdownAndExit();
            }
        });

        ThemeManager.applyThemeTo(frame.getContentPane());
        frame.setVisible(true);
    }

    private void scheduleAction() {
        String content = contentArea.getText().trim();
        String timeStr = timeField.getText().trim();
        String platform = (String) platformBox.getSelectedItem();
        if (content.isEmpty() || timeStr.isEmpty()) {
            statusLabel.setText("⚠️ Provide content and time.");
            return;
        }
        try {
            LocalDateTime scheduledTime = LocalDateTime.parse(timeStr, FORMATTER);
            long delay = Duration.between(LocalDateTime.now(), scheduledTime).toMillis();
            if (delay <= 0) { statusLabel.setText("⚠️ Time must be in the future."); return; }

            int id = nextId.getAndIncrement();
            Post p = new Post(id, content, scheduledTime, platform);
            Database.savePost(p);
            posts.put(id, p);
            ScheduledFuture<?> future = scheduler.schedule(() -> publishPost(id), delay, TimeUnit.MILLISECONDS);
            scheduledTasks.put(id, future);

            SwingUtilities.invokeLater(() -> {
                scheduledModel.addRow(new Object[]{id, scheduledTime.format(FORMATTER), platform, content});
                statusLabel.setText("✅ Post #" + id + " scheduled for " + scheduledTime.format(FORMATTER));
                contentArea.setText(""); timeField.setText("");
            });
        } catch (Exception ex) {
            statusLabel.setText("❌ Invalid date/time format. Use yyyy-MM-dd HH:mm");
        }
    }

    private void publishPost(int id) {
        Post p = posts.get(id);
        if (p == null) return;
        SwingUtilities.invokeLater(() -> {
            removeScheduledRowById(id);
            publishedModel.addRow(new Object[]{id, LocalDateTime.now().format(FORMATTER), p.getPlatform(), p.getContent()});
            JOptionPane.showMessageDialog(frame,
                    "🚀 Post #" + id + " published to " + p.getPlatform() + "!\n\n" + p.getContent(),
                    "Post Published", JOptionPane.INFORMATION_MESSAGE);
            statusLabel.setText("✅ Post #" + id + " published to " + p.getPlatform());
        });
        posts.remove(id);
        scheduledTasks.remove(id);
        publishedCount.incrementAndGet();
        Database.markPublished(id);
    }

    private void editAction() {
        int r = scheduledTable.getSelectedRow();
        if (r == -1) { statusLabel.setText("⚠️ Select scheduled post to edit."); return; }
        int id = (int) scheduledModel.getValueAt(r, 0);
        Post p = posts.get(id);
        if (p == null) { statusLabel.setText("⚠️ Post not found."); return; }

        contentArea.setText(p.getContent());
        timeField.setText(p.getScheduledTime().format(FORMATTER));
        platformBox.setSelectedItem(p.getPlatform());

        int res = JOptionPane.showConfirmDialog(frame,
                "Update post #" + id + " with edited content & time?",
                "Confirm Edit", JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION) { statusLabel.setText("Edit canceled."); return; }

        ScheduledFuture<?> old = scheduledTasks.get(id);
        if (old != null) old.cancel(false);

        try {
            LocalDateTime newTime = LocalDateTime.parse(timeField.getText().trim(), FORMATTER);
            long delay = Duration.between(LocalDateTime.now(), newTime).toMillis();
            if (delay <= 0) { statusLabel.setText("⚠️ New time must be future."); return; }

            p.setContent(contentArea.getText().trim());
            p.setScheduledTime(newTime);
            p.setPlatform((String) platformBox.getSelectedItem());

            ScheduledFuture<?> future = scheduler.schedule(() -> publishPost(id), delay, TimeUnit.MILLISECONDS);
            scheduledTasks.put(id, future);

            scheduledModel.setValueAt(p.getScheduledTime().format(FORMATTER), r, 1);
            scheduledModel.setValueAt(p.getPlatform(), r, 2);
            scheduledModel.setValueAt(p.getContent(), r, 3);

            statusLabel.setText("✏️ Post #" + id + " updated & rescheduled for " + newTime.format(FORMATTER));
            contentArea.setText(""); timeField.setText("");
        } catch (Exception ex) {
            statusLabel.setText("❌ Invalid date/time format (on edit). Use yyyy-MM-dd HH:mm");
        }
    }

    private void deleteAction() {
        int r = scheduledTable.getSelectedRow();
        if (r == -1) { statusLabel.setText("⚠️ Select scheduled post to delete."); return; }
        int id = (int) scheduledModel.getValueAt(r, 0);
        int res = JOptionPane.showConfirmDialog(frame, "Delete post #" + id + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (res != JOptionPane.YES_OPTION) { statusLabel.setText("Delete canceled."); return; }

        ScheduledFuture<?> f = scheduledTasks.get(id);
        if (f != null) f.cancel(false);

        posts.remove(id);
        scheduledTasks.remove(id);
        removeScheduledRowById(id);
        deletedCount.incrementAndGet();
        Database.deletePost(id);

        statusLabel.setText("🗑️ Post #" + id + " deleted.");
    }

    private void removeScheduledRowById(int id) {
        for (int i = 0; i < scheduledModel.getRowCount(); i++) {
            if ((int) scheduledModel.getValueAt(i, 0) == id) {
                scheduledModel.removeRow(i);
                return;
            }
        }
    }

    private void loadSelectedToEditor() {
        int r = scheduledTable.getSelectedRow();
        if (r == -1) return;
        int id = (int) scheduledModel.getValueAt(r, 0);
        Post p = posts.get(id);
        if (p == null) return;
        contentArea.setText(p.getContent());
        timeField.setText(p.getScheduledTime().format(FORMATTER));
        platformBox.setSelectedItem(p.getPlatform());
        statusLabel.setText("Loaded post #" + id + " into editor. Edit and confirm.");
    }

    private void shutdownAndExit() {
        scheduledTasks.values().forEach(f -> {
            try { f.cancel(false); } catch (Exception ignored) {}
        });
        scheduler.shutdownNow();
        frame.dispose();
        System.exit(0);
    }

    // Analytics getters
    public static int getPublishedCount() { return publishedCount.get(); }
    public static int getDeletedCount() { return deletedCount.get(); }
    public static int getScheduledCount() { return posts.size(); }
}
