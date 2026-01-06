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
    <title>Upload Video</title>

    <style>
        body {
            font-family: "Segoe UI", sans-serif;
            background: #eef1f5;
            margin: 0;
            padding: 60px 0;
            display: flex;
            justify-content: center;
        }

        .upload-container {
            width: 520px;
            padding: 35px;
            background: #ffffff;
            border-radius: 18px;
            box-shadow: 0 10px 45px rgba(0,0,0,0.12);
            border: 1px solid #e5e7eb;
            animation: fadeIn 0.6s ease-in-out;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }

        h2 {
            text-align: center;
            margin-bottom: 30px;
            font-size: 28px;
            color: #1f2937;
            font-weight: 700;
        }

        .form-group {
            margin-bottom: 22px;
        }

        label {
            font-size: 15px;
            font-weight: 600;
            color: #374151;
            margin-bottom: 8px;
            display: block;
        }

        input[type=text],
        textarea,
        select {
            width: 100%;
            padding: 13px;
            border: 1px solid #cbd5e1;
            border-radius: 10px;
            background: #fafafa;
            color: #1f2937;
            font-size: 15px;
            outline: none;
            transition: all 0.25s ease;
        }

        input[type=text]:focus,
        textarea:focus,
        select:focus {
            border-color: #3b82f6;
            box-shadow: 0 0 10px rgba(59,130,246,0.35);
            background: #fff;
        }

        textarea {
            height: 110px;
            resize: none;
        }

        input[type=file] {
            margin-top: 8px;
            font-size: 14px;
        }

        button {
            width: 100%;
            padding: 14px;
            background: #3b82f6;
            color: #fff;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            font-size: 17px;
            letter-spacing: 0.4px;
            font-weight: 600;
            transition: 0.28s ease;
            box-shadow: 0 6px 20px rgba(59,130,246,0.35);
        }

        button:hover {
            background: #2563eb;
            transform: translateY(-2px);
            box-shadow: 0 8px 24px rgba(59,130,246,0.45);
        }

        .message {
            padding: 12px;
            border-radius: 8px;
            font-weight: bold;
            text-align: center;
            margin-bottom: 20px;
            font-size: 14px;
        }

        .success { background: #d1fae5; color: #065f46; border: 1px solid #10b981; }
        .error { background: #fee2e2; color: #991b1b; border: 1px solid #ef4444; }

    </style>
</head>

<body>

<div class="upload-container">
    <h2>Upload Video</h2>

    <c:if test="${not empty sessionScope.message}">
        <div class="message success">${sessionScope.message}</div>
        <c:remove var="message" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.error}">
        <div class="message error">${sessionScope.error}</div>
        <c:remove var="error" scope="session"/>
    </c:if>

    <form action="uploadVideo" method="post" enctype="multipart/form-data">

        <div class="form-group">
            <label>Title:</label>
            <input type="text" name="title" required>
        </div>

        <div class="form-group">
            <label>Description:</label>
            <textarea name="description"></textarea>
        </div>

        <div class="form-group">
            <label>Category:</label>
            <select name="categoryId" required>
                <option value="">--Select Category--</option>
                <option value="1">Song</option>
                <option value="2">Movie</option>
                <option value="3">Education</option>
                <option value="4">Technology</option>
                <option value="5">Comedy</option>
                <option value="6">Gaming</option>
                <option value="7">News</option>
                <option value="8">Sports</option>
            </select>
        </div>

        <div class="form-group">
            <label>Video File:</label>
            <input type="file" name="videoFile" accept="video/*" required>
        </div>

        <div class="form-group">
            <label>Thumbnail (optional):</label>
            <input type="file" name="thumbnail" accept="image/*">
        </div>

        <button type="submit">Upload</button>
    </form>

</div>

</body>
</html>
