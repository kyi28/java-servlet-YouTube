<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Create Channel</title>

    <style>
        body {
            font-family: 'Segoe UI', sans-serif;
            background: linear-gradient(135deg, #1e1e1e, #3a3a3a);
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            margin: 0;
        }

        .container {
            width: 450px;
            padding: 30px;
            backdrop-filter: blur(15px);
            background: rgba(255, 255, 255, 0.12);
            border-radius: 18px;
            box-shadow: 0 10px 35px rgba(0,0,0,0.55);
            border: 1px solid rgba(255,255,255,0.25);
            color: #fff;
            animation: fadeIn 0.8s ease-in-out;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(25px); }
            to { opacity: 1; transform: translateY(0); }
        }

        h2 {
            text-align: center;
            margin-bottom: 25px;
            font-size: 28px;
            font-weight: 600;
            letter-spacing: 1px;
            color: #ffffff;
            text-shadow: 0 2px 5px rgba(0,0,0,0.4);
        }

        label {
            font-size: 14px;
            display: block;
            margin-bottom: 6px;
            font-weight: 600;
            color: #f1f1f1;
        }

        input[type=text],
        textarea {
            width: 100%;
            padding: 12px;
            margin-bottom: 18px;
            border: none;
            border-radius: 8px;
            background: rgba(255,255,255,0.20);
            color: #fff;
            outline: none;
            transition: 0.3s ease;
            font-size: 14px;
        }

        input[type=text]:focus,
        textarea:focus {
            background: rgba(255,255,255,0.28);
            box-shadow: 0 0 10px rgba(255,255,255,0.35);
        }

        textarea {
            height: 100px;
            resize: none;
        }

        input[type=file] {
            margin-bottom: 18px;
            color: #fff;
        }

        input[type=submit] {
            width: 100%;
            padding: 12px;
            background: linear-gradient(135deg, #ff3838, #cc0000);
            color: #fff;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-size: 16px;
            font-weight: bold;
            transition: 0.3s ease;
            box-shadow: 0 4px 18px rgba(255,0,0,0.4);
            letter-spacing: 1px;
        }

        input[type=submit]:hover {
            background: linear-gradient(135deg, #ff0000, #aa0000);
            transform: translateY(-2px);
        }

        #logoPreview {
            display: none;
            width: 150px;
            height: 150px;
            border-radius: 50%;
            object-fit: cover;
            border: 3px solid rgba(255,255,255,0.5);
            box-shadow: 0 4px 20px rgba(0,0,0,0.45);
            margin: 15px auto;
            display: block;
        }

        a {
            display: block;
            text-align: center;
            margin-top: 18px;
            color: #ff7b7b;
            text-decoration: none;
            font-weight: bold;
        }

        a:hover {
            text-decoration: underline;
        }

        .message {
            padding: 12px;
            border-radius: 8px;
            margin-bottom: 15px;
            font-weight: bold;
            text-align: center;
            backdrop-filter: blur(15px);
            border: 1px solid rgba(255,255,255,0.25);
        }

        .error { background: rgba(255, 0, 0, 0.40); color: #fff; }
        .success { background: rgba(0, 255, 0, 0.35); color: #fff; }

    </style>
</head>

<body>

<div class="container">
    <h2>Create Channel</h2>

    <c:if test="${not empty sessionScope.error}">
        <div class="message error">${sessionScope.error}</div>
        <c:remove var="error" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.message}">
        <div class="message success">${sessionScope.message}</div>
        <c:remove var="message" scope="session"/>
    </c:if>

    <form action="createChannel" method="post" enctype="multipart/form-data">
        <label>Channel Name:</label>
        <input type="text" name="channelName" placeholder="Enter channel name" required>

        <label>Description:</label>
        <textarea name="description" placeholder="Enter description"></textarea>

        <label>Logo:</label>
        <input type="file" name="logo" accept="image/*" onchange="previewLogo(event)">
        <img id="logoPreview" src="#" alt="Logo Preview">

        <input type="submit" value="Create Channel">
    </form>

    <a href="dashboard.jsp">Back to Dashboard</a>
</div>

<script>
    function previewLogo(event) {
        const input = event.target;
        const preview = document.getElementById('logoPreview');

        if (input.files && input.files[0]) {
            const reader = new FileReader();

            reader.onload = function(e) {
                preview.src = e.target.result;
                preview.style.display = 'block';
            };

            reader.readAsDataURL(input.files[0]);
        } else {
            preview.style.display = 'none';
        }
    }
</script>

</body>
</html>
