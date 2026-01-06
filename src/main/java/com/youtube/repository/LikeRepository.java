package com.youtube.repository;

import java.sql.*;

public class LikeRepository {
    private Connection conn;

    public LikeRepository(Connection conn) {
        this.conn = conn;
    }

    public boolean hasUserLiked(int userId, int videoId) throws SQLException {
        String sql = "SELECT * FROM likes WHERE user_id = ? AND video_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, videoId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    public void addLike(int userId, int videoId) throws SQLException {
        String sql = "INSERT INTO likes(user_id, video_id) VALUES(?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, videoId);
            stmt.executeUpdate();
        }

        String updateSql = "UPDATE videos SET likes_count = likes_count + 1 WHERE video_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
            stmt.setInt(1, videoId);
            stmt.executeUpdate();
        }
    }

    public int getLikeCount(int videoId) throws SQLException {
        String sql = "SELECT likes_count FROM videos WHERE video_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, videoId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("likes_count");
            }
        }
        return 0;
    }
}
