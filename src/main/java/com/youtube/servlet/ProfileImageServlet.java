package com.youtube.servlet;

import com.youtube.model.User;
import com.youtube.repository.UserRepository;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.DriverManager;

@WebServlet("/profileImage")
public class ProfileImageServlet extends HttpServlet {
	   private static final long serialVersionUID = 1L;
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "User ID missing");
            return;
        }

        int userId = Integer.parseInt(idStr);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/youtubeex", "root", "root");

            UserRepository userRepo = new UserRepository(conn);
            User user = userRepo.getUserById(userId);

            if (user != null && user.getProfilePicture() != null) {
                response.setContentType("image/png");
                OutputStream os = response.getOutputStream();
                os.write(user.getProfilePicture());
                os.flush();
                os.close();
            } else {
                // Default image
                response.sendRedirect("assets/default.png");
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving image");
        }
    }
}
