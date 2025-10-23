package com.schedulerapp;

import java.sql.*;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://localhost:3306/scheduler_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    static {
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver not found!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Insert a new post
    public static void insertPost(String content, String time, String platform, String status) {
        String sql = "INSERT INTO posts (content, scheduled_time, platform, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, content);
            stmt.setString(2, time);
            stmt.setString(3, platform);
            stmt.setString(4, status);
            stmt.executeUpdate();
            System.out.println("✅ Post inserted successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Fetch all posts
    public static void fetchPosts() {
        String sql = "SELECT * FROM posts";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(rs.getInt("id") + " | "
                        + rs.getString("content") + " | "
                        + rs.getString("platform") + " | "
                        + rs.getString("status"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Update post status
    public static void updateStatus(int id, String status) {
        String sql = "UPDATE posts SET status=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, id);
            stmt.executeUpdate();
            System.out.println("✅ Status updated for ID: " + id);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Delete post
    public static void deletePost(int id) {
        String sql = "DELETE FROM posts WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("🗑️ Post deleted for ID: " + id);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
