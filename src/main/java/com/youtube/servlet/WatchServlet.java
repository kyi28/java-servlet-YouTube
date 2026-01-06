package com.youtube.servlet;
import java.io.IOException;
import java.sql.Connection;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.youtube.model.Comment;
import com.youtube.model.User;
import com.youtube.model.Video;
import com.youtube.repository.CommentRepository;
import com.youtube.repository.VideoRepository;
import com.youtube.util.DatabaseConnection;

@WebServlet("/watch")
public class WatchServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("currentUser") : null;

        String videoIdStr = request.getParameter("videoId");
        if (videoIdStr == null) {
            response.sendRedirect("dashboard");
            return;
        }

        int videoId = Integer.parseInt(videoIdStr);

        try (Connection conn = DatabaseConnection.getConnection()) {
            VideoRepository videoRepo = new VideoRepository(conn);
            CommentRepository commentRepo = new CommentRepository(conn);

            Video video = videoRepo.getVideoById(videoId);
            if (video == null) {
                response.sendRedirect("dashboard");
                return;
            }

            // Increment views
            videoRepo.incrementViews(videoId);

            // Load comments
            List<Comment> comments = commentRepo.getCommentsByVideo(videoId);

            request.setAttribute("video", video);
            request.setAttribute("comments", comments);
            request.getRequestDispatcher("watch.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("dashboard");
        }
    }
}
