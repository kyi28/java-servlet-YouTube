package com.youtube.servlet;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.youtube.model.User;
import com.youtube.repository.UserRepository;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        String email = request.getParameter("email").trim();
        String password = request.getParameter("password").trim();

        if(email.isEmpty() || password.isEmpty()) {
            request.setAttribute("error", "Email and Password are required!");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/youtubeex","root","root")) {

                UserRepository repo = new UserRepository(conn);

                // Check if email exists
                if(!repo.isEmailExist(email)) {
                    request.setAttribute("error", "Email is not registered!");
                    request.getRequestDispatcher("login.jsp").forward(request, response);
                    return;
                }

                // Check email & password
                User user = repo.getUserByEmailAndPassword(email, password);
                if(user != null) {
                    HttpSession session = request.getSession();
                    session.setAttribute("currentUser", user);

                    // ✅ Redirect to DashboardServlet, not JSP
                    response.sendRedirect("dashboard");
                } else {
                    request.setAttribute("error", "Incorrect password!");
                    request.getRequestDispatcher("login.jsp").forward(request, response);
                }
            }

        } catch(Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Server Error: " + e.getMessage());
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}
