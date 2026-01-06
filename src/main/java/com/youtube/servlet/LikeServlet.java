package com.youtube.servlet;

import com.youtube.model.User;
import com.youtube.model.Video;
import com.youtube.repository.LikeRepository;
import com.youtube.repository.VideoRepository;
import com.youtube.util.DatabaseConnection;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@WebServlet("/like")
public class LikeServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("currentUser") : null;

        if (user == null) {
            response.getWriter().write("error");
            return;
        }

        int videoId = Integer.parseInt(request.getParameter("videoId"));

        try (Connection conn = DatabaseConnection.getConnection()) {
            VideoRepository videoRepo = new VideoRepository(conn);
            videoRepo.incrementLikes(videoId);

            Video video = videoRepo.getVideoById(videoId);
            response.getWriter().write(String.valueOf(video.getLikesCount()));

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("error");
        }
    }
}
