package com.youtube.servlet;

import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import com.youtube.model.User;
import com.youtube.repository.UserRepository;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        String name = request.getParameter("name").trim();
        String email = request.getParameter("email").trim();
        String password = request.getParameter("password").trim();
        String phone = request.getParameter("phone").trim();

        try {
            // 1️⃣ Required fields validation
            if(name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
                request.setAttribute("error", "All fields are required!");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                return;
            }

            // 2️⃣ Email format validation
            String emailPattern = "^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,6}$";
            if(!email.matches(emailPattern)) {
                request.setAttribute("error", "Invalid email format!");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                return;
            }

            // 3️⃣ Password length validation
            if(password.length() < 6) {
                request.setAttribute("error", "Password must be at least 6 characters!");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                return;
            }

            // 4️⃣ Phone length validation
            if(phone.length() != 11 || !phone.matches("\\d+")) {
                request.setAttribute("error", "Phone must be exactly 11 digits!");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                return;
            }

            // 5️⃣ Connect to DB
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/youtubeex","root","root");
            UserRepository repo = new UserRepository(conn);

            // 6️⃣ Duplicate email check
            if(repo.isEmailExist(email)) {
                request.setAttribute("error", "Email already registered!");
                request.getRequestDispatcher("register.jsp").forward(request, response);
                conn.close();
                return;
            }

            // 7️⃣ Save user
            User user = new User();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(password);
            user.setPhone(phone);

            boolean success = repo.saveUser(user);
            conn.close();

            if(success) {
                request.setAttribute("success", "Registration successful! Please login.");
                request.getRequestDispatcher("login.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "Registration failed!");
                request.getRequestDispatcher("register.jsp").forward(request, response);
            }

        } catch(Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Server Error: " + e.getMessage());
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }
}
