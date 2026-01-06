package com.youtube.servlet;

import com.youtube.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/addComment")
public class CommentServlet extends HttpServlet {

    private final String DB_URL = "jdbc:mysql://localhost:3306/youtubeex";
    private final String DB_USER = "root";
    private final String DB_PASSWORD = "root";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = (User) request.getSession().getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int videoId = Integer.parseInt(request.getParameter("videoId"));
        String message = request.getParameter("message");

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {

            // Insert comment
            String insertSql = "INSERT INTO comments(message, user_id, video_id, created_at) VALUES(?, ?, ?, NOW())";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, message);
                ps.setInt(2, user.getUserId());
                ps.setInt(3, videoId);
                ps.executeUpdate();
            }

            // Increment comment count in videos table
            String updateVideoSql = "UPDATE videos SET comments_count = comments_count + 1 WHERE video_id = ?";
            try (PreparedStatement psVideo = conn.prepareStatement(updateVideoSql)) {
                psVideo.setInt(1, videoId);
                psVideo.executeUpdate();
            }

            // Redirect back to same video page
            response.sendRedirect("watch?videoId=" + videoId);

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(500, "Database error");
        }
    }
}
