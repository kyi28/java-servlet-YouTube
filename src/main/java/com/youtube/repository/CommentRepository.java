package com.youtube.repository;

import com.youtube.model.Comment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentRepository {

    private Connection conn;

    public CommentRepository(Connection conn) {
        this.conn = conn;
    }

    // Add a comment
    public void addComment(int userId, int videoId, String message, Timestamp createdAt) throws SQLException {
        String sql = "INSERT INTO comments(message, user_id, video_id, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, message);
            ps.setInt(2, userId);
            ps.setInt(3, videoId);
            ps.setTimestamp(4, createdAt);
            ps.executeUpdate();
        }
    }

    // Get comments by video
    public List<Comment> getCommentsByVideo(int videoId) throws SQLException {
        List<Comment> list = new ArrayList<>();
        String sql = "SELECT * FROM comments WHERE video_id = ? ORDER BY created_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, videoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comment comment = new Comment();
                    comment.setCommentId(rs.getInt("comment_id"));
                    comment.setMessage(rs.getString("message"));
                    comment.setUserId(rs.getInt("user_id"));
                    comment.setVideoId(rs.getInt("video_id"));
                    comment.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(comment);
                }
            }
        }
        return list;
    }

    // Optional: remove comment
    public void removeComment(int commentId) throws SQLException {
        String sql = "DELETE FROM comments WHERE comment_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, commentId);
            ps.executeUpdate();
        }
    }
}
