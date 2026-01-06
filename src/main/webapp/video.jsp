<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.youtube.model.User" %>

<%
    User user = (User) session.getAttribute("currentUser");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Videos - MyTube</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        body { margin:0; font-family: Arial, sans-serif; background:#f9f9f9; }
        .header { display:flex; justify-content:space-between; align-items:center; padding:10px 20px; background:#fff; border-bottom:1px solid #ddd; }
        .logo { font-size:24px; font-weight:bold; color:#cc0000; }
        .user-actions a { margin-left:10px; text-decoration:none; padding:6px 12px; background:#cc0000; color:#fff; border-radius:4px; }
        .videos-container { display:grid; grid-template-columns:repeat(auto-fill,minmax(250px,1fr)); gap:20px; padding:20px; }
        .video-card { background:#fff; border-radius:6px; overflow:hidden; border:1px solid #ddd; }
        .video-thumbnail { width:100%; height:140px; object-fit:cover; background:#ccc; display:flex; align-items:center; justify-content:center; font-size:20px; color:#666; }
        .video-details { padding:10px; }
        .video-title { font-weight:bold; margin-bottom:6px; font-size:14px; }
        .video-description { font-size:12px; color:#666; margin-bottom:6px; }
        .watch-btn { text-decoration:none; padding:4px 8px; background:#cc0000; color:#fff; border-radius:4px; font-size:12px; }
        .watch-btn:hover { background:#ff3333; }
        @media(max-width:768px){ .videos-container{ grid-template-columns:1fr; } }
    </style>
</head>
<body>

<div class="header">
    <div class="logo">MyTube</div>
    <div class="user-actions">
        <a href="createChannel">Create Channel</a>
        <a href="uploadVideo">Upload Video</a>
        <a href="#">Profile</a>
    </div>
</div>

<div class="videos-container">
    <c:choose>
        <c:when test="${not empty videos}">
            <c:forEach var="vid" items="${videos}">
                <div class="video-card">
                    <div class="video-thumbnail">
                        <c:choose>
                            <c:when test="${not empty vid.thumbnailPath}">
                                <img src="${vid.thumbnailPath}" style="width:100%;height:100%;object-fit:cover;">
                            </c:when>
                            <c:otherwise>
                                <i class="fas fa-play-circle"></i>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div class="video-details">
                        <div class="video-title">${vid.title}</div>
                        <div class="video-description">${vid.description}</div>
                        <a href="${vid.videoPath}" target="_blank" class="watch-btn"><i class="fas fa-play"></i> Watch</a>
                    </div>
                </div>
            </c:forEach>
        </c:when>
        <c:otherwise>
            <p style="padding:20px;">No videos uploaded yet. <a href="uploadVideo">Upload one</a></p>
        </c:otherwise>
    </c:choose>
</div>

</body>
</html>
