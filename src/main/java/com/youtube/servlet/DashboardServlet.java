package com.youtube.servlet;

import com.youtube.model.User;
import com.youtube.model.Video;
import com.youtube.repository.VideoRepository;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Base64;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/youtubeex", "root", "root"
        );
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User user = (User) session.getAttribute("currentUser");

        // Convert profile picture to Base64 if exists
        if (user.getProfilePicture() != null && user.getProfilePicture().length > 0) {
            String base64Image = Base64.getEncoder().encodeToString(user.getProfilePicture());
            request.setAttribute("profileBase64", base64Image);
        } else {
            request.setAttribute("profileBase64", null);
        }

        request.setAttribute("user", user);

        try (Connection conn = getConnection()) {
            VideoRepository videoRepo = new VideoRepository(conn);

            // Load all videos for dashboard
            List<Video> videos = videoRepo.getAllVideos();
            request.setAttribute("videos", videos);

            request.getRequestDispatcher("dashboard.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.jsp");
        }
    }
}
