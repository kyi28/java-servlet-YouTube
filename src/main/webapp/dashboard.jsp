<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.youtube.model.User" %>
<%@ page import="java.util.Base64" %>

<%
    User user = (User) session.getAttribute("currentUser");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<c:set var="user" value="${sessionScope.currentUser}" />

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Dashboard - YouTubeEx</title>
    <style>
        body { 
            margin: 0; 
            font-family: Arial, sans-serif; 
            background: #f5f5f5;
        }
        
        .sidebar {
            width: 240px; 
            position: fixed; 
            top: 0; 
            left: 0; 
            height: 100vh;
            background: linear-gradient(135deg, #6a11cb, #2575fc); 
            color: white; 
            padding: 20px;
            z-index: 100;
        }
        
        .sidebar h2 {
            margin-top: 0;
            margin-bottom: 30px;
            color: white;
        }
        
        .sidebar a {
            display: block; 
            margin: 12px 0; 
            color: white; 
            text-decoration: none; 
            padding: 12px 15px;
            border-radius: 8px; 
            background: rgba(255, 255, 255, 0.1);
            transition: all 0.3s ease;
        }
        
        .sidebar a:hover {
            background: rgba(255, 255, 255, 0.25);
            transform: translateX(5px);
        }
        
        .topbar {
            height: 60px; 
            width: calc(100% - 240px); 
            position: fixed; 
            top: 0; 
            left: 240px;
            background: white; 
            display: flex; 
            align-items: center; 
            justify-content: center;
            padding: 0 25px; 
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1); 
            z-index: 99;
        }
        
        .search-box {
            position: absolute;
            left: 50%;
            transform: translateX(-50%);
            width: 500px;
        }
        
        .search-box form {
            width: 100%;
        }
        
        .search-box input {
            width: 100%; 
            padding: 10px 20px; 
            border-radius: 24px; 
            border: 1px solid #ddd;
            font-size: 14px;
            transition: all 0.3s ease;
            background: #f8f8f8;
        }
        
        .search-box input:focus {
            outline: none;
            border-color: #6a11cb;
            box-shadow: 0 0 0 2px rgba(106, 17, 203, 0.1);
            background: white;
        }
        
        .profile-area {
            cursor: pointer; 
            position: absolute;
            right: 25px;
        }
        
        .profile-circle {
            width: 42px; 
            height: 42px; 
            border-radius: 50%; 
            overflow: hidden; 
            border: 2px solid #6a11cb;
            transition: all 0.3s ease;
        }
        
        .profile-circle:hover {
            border-color: #2575fc;
            transform: scale(1.05);
        }
        
        .profile-circle img {
            width: 100%; 
            height: 100%; 
            object-fit: cover;
        }
        
        .dropdown {
            display: none; 
            position: absolute; 
            right: 0; 
            top: 55px; 
            background: white; 
            width: 200px; 
            border-radius: 10px;
            box-shadow: 0 5px 20px rgba(0, 0, 0, 0.15); 
            overflow: hidden;
            z-index: 101;
        }
        
        .dropdown a {
            display: block; 
            padding: 14px 20px; 
            color: #333; 
            text-decoration: none; 
            border-bottom: 1px solid #f0f0f0;
            transition: all 0.2s ease;
        }
        
        .dropdown a:hover {
            background: #f8f8f8;
            color: #6a11cb;
            padding-left: 25px;
        }
        
        .dropdown a:last-child {
            border-bottom: none;
            color: #e74c3c;
        }
        
        .content {
            margin-left: 260px; 
            margin-top: 90px; 
            padding: 25px;
        }
        
        .content h2 {
            margin-top: 0;
            margin-bottom: 25px;
            color: #333;
            font-size: 24px;
        }
        
        .video-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
            gap: 25px;
        }
        
        .video-card {
            background: white; 
            border-radius: 12px;
            box-shadow: 0 3px 10px rgba(0, 0, 0, 0.08); 
            overflow: hidden;
            transition: all 0.3s ease;
            cursor: pointer;
        }
        
        .video-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
        }
        
        .video-thumbnail {
            width: 100%; 
            height: 160px; 
            object-fit: cover;
            display: block;
        }
        
        .video-info {
            padding: 18px;
        }
        
        .video-title {
            font-weight: bold; 
            font-size: 16px; 
            margin-bottom: 8px;
            color: #333;
            line-height: 1.4;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            overflow: hidden;
        }
        
        .video-stats {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-top: 15px;
        }
        
        .views {
            color: #666; 
            font-size: 13px;
        }
        
        .watch-btn {
            display: inline-block;
            background: #6a11cb;
            color: white;
            padding: 8px 16px;
            border-radius: 6px;
            text-decoration: none;
            font-size: 14px;
            font-weight: 500;
            transition: all 0.3s ease;
        }
        
        .watch-btn:hover {
            background: #2575fc;
        }
        
        .no-videos {
            text-align: center;
            padding: 50px 20px;
            color: #888;
            font-size: 16px;
        }
        
        /* Responsive adjustments */
        @media (max-width: 1200px) {
            .search-box {
                width: 450px;
            }
        }
        
        @media (max-width: 1024px) {
            .video-grid {
                grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
            }
            
            .search-box {
                width: 400px;
            }
        }
        
        @media (max-width: 900px) {
            .search-box {
                width: 350px;
            }
        }
        
        @media (max-width: 768px) {
            .sidebar {
                width: 200px;
            }
            
            .topbar {
                width: calc(100% - 200px);
                left: 200px;
                padding: 0 15px;
            }
            
            .content {
                margin-left: 220px;
            }
            
            .search-box {
                width: 300px;
                left: calc(50% + 20px); /* ညာဘက်ကို နည်းနည်းရွေ့ */
                transform: translateX(-50%);
            }
            
            .profile-area {
                right: 15px;
            }
        }
        
        @media (max-width: 640px) {
            .search-box {
                width: 250px;
            }
        }
        
        @media (max-width: 576px) {
            .sidebar {
                width: 180px;
            }
            
            .topbar {
                width: calc(100% - 180px);
                left: 180px;
            }
            
            .content {
                margin-left: 200px;
            }
            
            .search-box {
                width: 200px;
            }
        }
    </style>

    <script>
        function toggleDropdown(){
            const menu = document.getElementById("dropdownMenu");
            menu.style.display = menu.style.display === "block" ? "none" : "block";
        }
        
        window.onclick = function(event){
            if(!event.target.closest('.profile-area')){
                const menu = document.getElementById("dropdownMenu");
                if(menu) menu.style.display = 'none';
            }
        }
        
        document.addEventListener('keydown', function(event) {
            if (event.key === 'Escape') {
                const menu = document.getElementById("dropdownMenu");
                if(menu) menu.style.display = 'none';
            }
        });
        
        // Search box focus effect
        document.addEventListener('DOMContentLoaded', function() {
            const searchInput = document.querySelector('.search-box input');
            if(searchInput) {
                searchInput.addEventListener('focus', function() {
                    this.style.width = '520px';
                    this.style.boxShadow = '0 0 0 3px rgba(106, 17, 203, 0.2)';
                });
                
                searchInput.addEventListener('blur', function() {
                    this.style.width = '100%';
                    this.style.boxShadow = '';
                });
            }
        });
    </script>
</head>
<body>

<div class="sidebar">
    <h2>YouTubeEx</h2>
    <a href="create_channel.jsp">➕ Create Channel</a>
    <a href="upload_video.jsp">⬆️ Upload Video</a>
    <a href="#">📁 My Playlists</a>
    <a href="#">❤️ Liked Videos</a>
    <a href="#">⚙️ Settings</a>
</div>

<div class="topbar">
    <div class="search-box">
        <form action="search" method="get">
            <input type="text" name="query" placeholder="Search videos..." autocomplete="off">
        </form>
    </div>

    <div class="profile-area" onclick="toggleDropdown()">
        <div class="profile-circle">
            <c:choose>
                <c:when test="${user.profilePicture != null}">
                    <%
                        byte[] picBytes = user.getProfilePicture();
                        String base64Pic = Base64.getEncoder().encodeToString(picBytes);
                    %>
                    <img src="data:image/png;base64,<%= base64Pic %>" alt="Profile Picture" />
                </c:when>
                <c:otherwise>
                    <img src="assets/default.png" alt="Default Profile" />
                </c:otherwise>
            </c:choose>
        </div>
        <div class="dropdown" id="dropdownMenu">
            <a href="profile">👤 My Profile</a>
            <a href="upload_video.jsp">⬆️ Upload Video</a>
            <a href="logout">🚪 Logout</a>
        </div>
    </div>
</div>

<div class="content">
    <h2>All Videos</h2>

    <c:if test="${videos == null || videos.size() == 0}">
        <div class="no-videos">
            <p>No videos available yet. Start by uploading your first video!</p>
            <a href="upload_video.jsp" class="watch-btn" style="margin-top: 15px;">Upload Video</a>
        </div>
    </c:if>

    <c:if test="${videos != null && videos.size() > 0}">
        <div class="video-grid">
            <c:forEach var="v" items="${videos}">
                <div class="video-card">
                    <img src="uploads/thumbs/${v.thumbnailPath != null ? v.thumbnailPath : 'assets/default-thumbnail.jpg'}" 
                         alt="${v.title}" class="video-thumbnail">
                    <div class="video-info">
                        <div class="video-title">${v.title}</div>
                        <div class="video-stats">
                            <div class="views">${v.viewsCount} views</div>
                            <a href="watch?videoId=${v.videoId}" class="watch-btn">▶️ Watch</a>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:if>
</div>

</body>
</html>