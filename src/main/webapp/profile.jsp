<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.youtube.model.User" %>
<%@ page import="java.util.Base64" %>
<%
    User user = (User) request.getAttribute("user");
    String message = (String) session.getAttribute("message");
    String error = (String) session.getAttribute("error");
    
    if (message != null) {
        session.removeAttribute("message");
    }
    if (error != null) {
        session.removeAttribute("error");
    }
    
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Profile</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #f5f5f5;
            line-height: 1.6;
        }
        
        .container {
            max-width: 800px;
            margin: 50px auto;
            padding: 20px;
        }
        
        .profile-card {
            background: white;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.1);
            overflow: hidden;
        }
        
        .profile-header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            padding: 40px 30px;
            text-align: center;
            color: white;
        }
        
        .profile-picture {
            width: 150px;
            height: 150px;
            border-radius: 50%;
            border: 5px solid white;
            object-fit: cover;
            margin-bottom: 20px;
            background-color: #ddd;
        }
        
        .profile-name {
            font-size: 28px;
            font-weight: bold;
            margin-bottom: 5px;
        }
        
        .profile-email {
            font-size: 18px;
            opacity: 0.9;
        }
        
        .profile-body {
            padding: 30px;
        }
        
        .info-group {
            margin-bottom: 25px;
            padding-bottom: 25px;
            border-bottom: 1px solid #eee;
        }
        
        .info-label {
            font-size: 14px;
            color: #666;
            text-transform: uppercase;
            letter-spacing: 1px;
            margin-bottom: 5px;
        }
        
        .info-value {
            font-size: 18px;
            color: #333;
            font-weight: 500;
        }
        
        .message {
            padding: 15px;
            border-radius: 8px;
            margin-bottom: 20px;
            text-align: center;
            font-weight: 500;
        }
        
        .success {
            background-color: #d4edda;
            color: #155724;
            border: 1px solid #c3e6cb;
        }
        
        .error {
            background-color: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
        }
        
        .btn {
            display: inline-block;
            padding: 12px 30px;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            border: none;
            border-radius: 50px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            text-decoration: none;
            transition: transform 0.3s, box-shadow 0.3s;
        }
        
        .btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(102, 126, 234, 0.4);
        }
        
        .form-group {
            margin-bottom: 20px;
        }
        
        .form-group label {
            display: block;
            margin-bottom: 8px;
            font-weight: 600;
            color: #555;
        }
        
        .form-group input {
            width: 100%;
            padding: 12px 15px;
            border: 2px solid #e1e1e1;
            border-radius: 8px;
            font-size: 16px;
            transition: border-color 0.3s;
        }
        
        .form-group input:focus {
            outline: none;
            border-color: #667eea;
        }
    </style>
</head>
<body>
    <div class="container">
        <% if (message != null) { %>
            <div class="message success">
                <%= message %>
            </div>
        <% } %>
        
        <% if (error != null) { %>
            <div class="message error">
                <%= error %>
            </div>
        <% } %>
        
        <div class="profile-card">
            <div class="profile-header">
                <% if (user.getProfilePicture() != null && user.getProfilePicture().length > 0) { 
                    String base64Image = Base64.getEncoder().encodeToString(user.getProfilePicture());
                %>
                    <img src="data:image/jpeg;base64,<%= base64Image %>" 
                         alt="Profile Picture" class="profile-picture">
                <% } else { %>
                    <img src="https://via.placeholder.com/150/667eea/ffffff?text=<%= user.getName().charAt(0) %>" 
                         alt="Profile Picture" class="profile-picture">
                <% } %>
                
                <h1 class="profile-name"><%= user.getName() %></h1>
                <p class="profile-email"><%= user.getEmail() %></p>
            </div>
            
            <div class="profile-body">
                <div class="info-group">
                    <div class="info-label">User ID</div>
                    <div class="info-value">#<%= user.getUserId() %></div>
                </div>
                
                <div class="info-group">
                    <div class="info-label">Phone Number</div>
                    <div class="info-value"><%= user.getPhone() != null ? user.getPhone() : "Not provided" %></div>
                </div>
                
                <div class="info-group">
                    <div class="info-label">Member Since</div>
                    <div class="info-value"><%= user.getCreatedAt() %></div>
                </div>
                
                <hr style="margin: 30px 0; border: none; border-top: 1px solid #eee;">
                
                <!-- Edit Profile Form -->
                <h2 style="margin-bottom: 25px; color: #333;">Edit Profile</h2>
                <form action="profile" method="post" enctype="multipart/form-data">
                    <div class="form-group">
                        <label for="name">Full Name</label>
                        <input type="text" id="name" name="name" 
                               value="<%= user.getName() %>" required>
                    </div>
                    
                    <div class="form-group">
                        <label for="phone">Phone Number</label>
                        <input type="tel" id="phone" name="phone" 
                               value="<%= user.getPhone() != null ? user.getPhone() : "" %>">
                    </div>
                    
                    <div class="form-group">
                        <label for="profilePicture">Profile Picture</label>
                        <input type="file" id="profilePicture" name="profilePicture" 
                               accept="image/*">
                    </div>
                    
                    <button type="submit" class="btn">Update Profile</button>
                </form>
            </div>
        </div>
        
        <div style="text-align: center; margin-top: 30px;">
            <a href="dashboard" class="btn">Back to Dashboard</a>
        </div>
    </div>
</body>
</html>