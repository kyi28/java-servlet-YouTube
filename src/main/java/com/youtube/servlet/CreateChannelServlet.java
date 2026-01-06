package com.youtube.servlet;

import com.youtube.model.Channel;
import com.youtube.model.User;
import com.youtube.repository.ChannelRepository;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;

@WebServlet("/createChannel")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 1,
        maxFileSize = 1024 * 1024 * 5,
        maxRequestSize = 1024 * 1024 * 10
)
public class CreateChannelServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("create_channel.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");
        String channelName = request.getParameter("channelName");
        String description = request.getParameter("description");
        Part logoPart = request.getPart("logo");

        try {
            byte[] logoBytes = null;
            if (logoPart != null && logoPart.getSize() > 0) {
                try (InputStream is = logoPart.getInputStream()) {
                    logoBytes = is.readAllBytes();
                }
            }

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/youtubeex", "root", "root"
            );

            ChannelRepository repo = new ChannelRepository(conn);

            // ⭐ ADD THIS: User already has channel?
            if (repo.isUserHasChannel(currentUser.getUserId())) {
                session.setAttribute("error", "You already created a channel! Only one channel is allowed.");
                response.sendRedirect("dashboard.jsp");
                conn.close();
                return;
            }

            Channel channel = new Channel();
            channel.setUserId(currentUser.getUserId());
            channel.setChannelName(channelName);
            channel.setDescription(description);
            channel.setLogo(logoBytes);
            channel.setStatus("active");

            boolean created = repo.createChannel(channel);
            conn.close();

            if (created) {
                session.setAttribute("message", "Channel created successfully!");
                response.sendRedirect("dashboard.jsp");   // ⭐ SUCCESS
            } else {
                session.setAttribute("error", "Failed to create channel!");
                response.sendRedirect("createChannel");   // back to create page
            }

        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error: " + e.getMessage());
            response.sendRedirect("createChannel");
        }
    }
}
