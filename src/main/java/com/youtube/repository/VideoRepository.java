package com.youtube.repository;

import com.youtube.model.Comment;
import com.youtube.model.Like;
import com.youtube.model.Video;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VideoRepository {

    private Connection conn;

    public VideoRepository(Connection conn) {
        this.conn = conn;
    }

    // 1️⃣ Save video
    public boolean saveVideo(Video video) throws SQLException {
        String sql = "INSERT INTO videos(channel_id, category_id, title, description, video_path, thumbnail_path, upload_time, views_count, likes_count, comments_count) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, video.getChannelId());
            ps.setInt(2, video.getCategoryId());
            ps.setString(3, video.getTitle());
            ps.setString(4, video.getDescription());
            ps.setString(5, video.getVideoPath());
            ps.setString(6, video.getThumbnailPath());
            ps.setTimestamp(7, video.getUploadTime());
            ps.setInt(8, video.getViewsCount());
            ps.setInt(9, video.getLikesCount());
            ps.setInt(10, video.getCommentsCount());
            return ps.executeUpdate() > 0;
        }
    }

    // 2️⃣ Get video by ID (FIXED)
    public Video getVideoById(int videoId) throws SQLException {
        String sql = "SELECT * FROM videos WHERE video_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, videoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToVideo(rs);
                }
            }
        }
        return null;
    }

    // 3️⃣ Get all videos of user
    public List<Video> getVideosByUser(int userId) throws SQLException {
        String sql = "SELECT v.* FROM videos v JOIN channels c ON v.channel_id = c.channel_id WHERE c.user_id = ? ORDER BY upload_time DESC";
        List<Video> videos = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) videos.add(mapRowToVideo(rs));
            }
        }
        return videos;
    }

    // 4️⃣ Get all videos
    public List<Video> getAllVideos() throws SQLException {
        String sql = "SELECT * FROM videos ORDER BY upload_time DESC";
        List<Video> list = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(mapRowToVideo(rs));
        }
        return list;
    }


    // 5️⃣ Increment view count
    public void incrementViews(int videoId) throws SQLException {
        String sql = "UPDATE videos SET views_count = views_count + 1 WHERE video_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, videoId);
            ps.executeUpdate();
        }
    }

    // 6️⃣ Add Like
    public void incrementLikes(int videoId) throws SQLException {
        String sql = "UPDATE videos SET likes_count = IFNULL(likes_count,0) + 1 WHERE video_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, videoId);
            stmt.executeUpdate();
        }
    }
    // 7️⃣ Remove Like
    public void decrementLikes(int videoId) throws SQLException {
        String sql = "UPDATE videos SET likes_count = likes_count - 1 WHERE video_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, videoId);
            ps.executeUpdate();
        }
    }

    // 8️⃣ Add Comment Count
    public void incrementComments(int videoId) throws SQLException {
        String sql = "UPDATE videos SET comments_count = comments_count + 1 WHERE video_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, videoId);
            ps.executeUpdate();
        }
    }

    // 9️⃣ Remove Comment count
    public void decrementComments(int videoId) throws SQLException {
        String sql = "UPDATE videos SET comments_count = comments_count - 1 WHERE video_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, videoId);
            ps.executeUpdate();
        }
    }

    // ⭐ mapRowToVideo
    private Video mapRowToVideo(ResultSet rs) throws SQLException {
        Video video = new Video();
        video.setVideoId(rs.getInt("video_id"));
        video.setChannelId(rs.getInt("channel_id"));
        video.setCategoryId(rs.getInt("category_id"));
        video.setTitle(rs.getString("title"));
        video.setDescription(rs.getString("description"));
        video.setVideoPath(rs.getString("video_path"));
        video.setThumbnailPath(rs.getString("thumbnail_path"));
        video.setUploadTime(rs.getTimestamp("upload_time"));
        video.setViewsCount(rs.getInt("views_count"));
        video.setLikesCount(rs.getInt("likes_count"));
        video.setCommentsCount(rs.getInt("comments_count"));

        return video;
    }

    // Like table functions
    public boolean addLike(Like like) throws SQLException {
        String sql = "INSERT INTO likes(user_id, video_id, created_at) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, like.getUserId());
            ps.setInt(2, like.getVideoId());
            ps.setTimestamp(3, like.getCreatedAt());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean removeLike(int userId, int videoId) throws SQLException {
        String sql = "DELETE FROM likes WHERE user_id = ? AND video_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, videoId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isLikedByUser(int userId, int videoId) throws SQLException {
        String sql = "SELECT * FROM likes WHERE user_id = ? AND video_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, videoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Comment functions
    public boolean addComment(Comment comment) throws SQLException {
        String sql = "INSERT INTO comments(message, user_id, video_id, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, comment.getMessage());
            ps.setInt(2, comment.getUserId());
            ps.setInt(3, comment.getVideoId());
            ps.setTimestamp(4, comment.getCreatedAt());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Comment> getCommentsByVideo(int videoId) throws SQLException {
        String sql = "SELECT * FROM comments WHERE video_id = ? ORDER BY created_at DESC";
        List<Comment> comments = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, videoId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Comment c = new Comment();
                    c.setCommentId(rs.getInt("comment_id"));
                    c.setMessage(rs.getString("message"));
                    c.setUserId(rs.getInt("user_id"));
                    c.setVideoId(rs.getInt("video_id"));
                    c.setCreatedAt(rs.getTimestamp("created_at"));
                    comments.add(c);
                }
            }
        }

        return comments;
    }
}
