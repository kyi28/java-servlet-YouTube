package com.youtube.servlet;

import com.youtube.model.User;
import com.youtube.repository.UserRepository;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;

@WebServlet("/profile")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 1,
    maxFileSize = 1024 * 1024 * 10,
    maxRequestSize = 1024 * 1024 * 100
)
public class ProfileServlet extends HttpServlet {
	   private static final long serialVersionUID = 1L;
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        System.out.println("=== ProfileServlet Debug ===");
        System.out.println("Session ID: " + (session != null ? session.getId() : "No session"));
        
        // Check if user is logged in
        if (session == null || session.getAttribute("currentUser") == null) {
            System.out.println("No currentUser found in session, redirecting to login");
            response.sendRedirect("login.jsp");
            return;
        }
        
        User currentUser = (User) session.getAttribute("currentUser");
        System.out.println("Current User ID from session: " + currentUser.getUserId());
        
        try {
            // Database connection
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/youtubeex", "root", "root");
            
            UserRepository userRepo = new UserRepository(conn);
            
            // Get latest user data from database
            User user = userRepo.getUserById(currentUser.getUserId());
            
            if (user != null) {
                // Update session with latest data
                session.setAttribute("currentUser", user);
                
                // Forward to profile page with user data
                request.setAttribute("user", user);
                request.getRequestDispatcher("profile.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "User not found!");
                request.getRequestDispatcher("error.jsp").forward(request, response);
            }
            
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Database error: " + e.getMessage());
            request.getRequestDispatcher("error.jsp").forward(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        User currentUser = (User) session.getAttribute("currentUser");
        int userId = currentUser.getUserId();
        
        // Get form data
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        Part profilePicturePart = request.getPart("profilePicture");
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/youtubeex", "root", "root");
            
            UserRepository userRepo = new UserRepository(conn);
            User user = userRepo.getUserById(userId);
            
            if (user != null) {
                user.setName(name);
                user.setEmail(email);
                user.setPhone(phone);
                
                // Handle profile picture upload
                if (profilePicturePart != null && profilePicturePart.getSize() > 0) {
                    byte[] profilePicture = profilePicturePart.getInputStream().readAllBytes();
                    boolean pictureUpdated = userRepo.updateProfilePicture(userId, profilePicture);
                    if (pictureUpdated) {
                        user.setProfilePicture(profilePicture);
                    }
                }
                
                // Update user information
                boolean updated = userRepo.updateUser(user);
                
                if (updated) {
                    // Update session with new data
                    User updatedUser = userRepo.getUserById(userId);
                    session.setAttribute("currentUser", updatedUser);
                    
                    session.setAttribute("message", "Profile updated successfully!");
                } else {
                    session.setAttribute("error", "Failed to update profile!");
                }
            }
            
            conn.close();
            response.sendRedirect("profile");
            
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error: " + e.getMessage());
            response.sendRedirect("profile");
        }
    }
}