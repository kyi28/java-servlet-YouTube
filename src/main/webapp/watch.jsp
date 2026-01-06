<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="com.youtube.model.User,com.youtube.model.Video,com.youtube.model.Comment,java.util.List" %>

<%
    User user = (User) session.getAttribute("currentUser");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    Video video = (Video) request.getAttribute("video");
    if (video == null) {
        response.sendRedirect("dashboard");
        return;
    }

    boolean likedByUser = request.getAttribute("likedByUser") != null 
                          ? (boolean) request.getAttribute("likedByUser") 
                          : false;

    List<Comment> comments = request.getAttribute("comments") != null 
                             ? (List<Comment>) request.getAttribute("comments") 
                             : new java.util.ArrayList<>();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8" />
    <title>${video.title}</title>
    <style>
        body { font-family: Arial; background:#f5f5f5; margin:0; padding:0; }
        .container { max-width:900px; margin:50px auto; padding:20px; background:white; border-radius:8px; }
        video { width:100%; max-height:500px; margin-bottom:15px; }
        .description { color:#555; margin-bottom:15px; }
        .like-button, .comment-button { padding:8px 16px; margin-top:5px; cursor:pointer; }
        .comment-section { margin-top:30px; }
        .comment { border-bottom:1px solid #ddd; padding:10px 0; }
        textarea { width:100%; padding:10px; margin-bottom:10px; resize:vertical; }
    </style>
</head>
<body>
<div class="container">
    <h2>${video.title}</h2>

    <video controls>
        <source src="${pageContext.request.contextPath}/uploads/videos/${video.videoPath}" type="video/mp4">
        Your browser does not support HTML5 video.
    </video>

    <p>Views: ${video.viewsCount}</p>
    <p class="description">${video.description}</p>

    <!-- Like Button -->
    <form action="${pageContext.request.contextPath}/like" method="post">
        <input type="hidden" name="videoId" value="${video.videoId}" />
        <button type="submit" class="like-button">
            <c:choose>
                <c:when test="${likedByUser}">Unlike (${video.likesCount})</c:when>
                <c:otherwise>Like (${video.likesCount})</c:otherwise>
            </c:choose>
        </button>
    </form>

    <!-- Comment Section -->
    <div class="comment-section">
        <h3>Comments (${video.commentsCount})</h3>

        <form action="${pageContext.request.contextPath}/addComment" method="post">
            <input type="hidden" name="videoId" value="${video.videoId}" />
            <textarea name="message" required placeholder="Add a comment"></textarea>
            <button type="submit" class="comment-button">Comment</button>
        </form>

        <c:forEach var="comment" items="${comments}">
            <div class="comment">
                <p><b>User ${comment.userId}:</b> ${comment.message}</p>
                <p><i>${comment.createdAt}</i></p>
            </div>
        </c:forEach>
    </div>
</div>
</body>
</html>
