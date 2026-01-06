package com.youtube.servlet;

import com.youtube.model.User;
import com.youtube.model.Video;
import com.youtube.repository.VideoRepository;
import com.youtube.repository.ChannelRepository;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.*;
import java.nio.file.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Timestamp;
import java.util.UUID;

@WebServlet("/uploadVideo")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 5,   // 5MB
        maxFileSize = 1024 * 1024 * 500,       // 500MB per file
        maxRequestSize = 1024 * 1024 * 600     // 600MB total
)
public class VideoUploadServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Relative folders inside webapp
    private static final String VIDEO_DIR = "uploads/videos";
    private static final String THUMB_DIR = "uploads/thumbs";

    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/youtubeex", "root", "root");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("upload_video.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("currentUser") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        User currentUser = (User) session.getAttribute("currentUser");

        try (Connection conn = getConnection()) {
            ChannelRepository channelRepo = new ChannelRepository(conn);
            int channelId = channelRepo.getChannelIdByUserId(currentUser.getUserId());

            if (channelId == 0) {
                session.setAttribute("error", "❗ Create a channel first.");
                response.sendRedirect("createChannel");
                return;
            }

            String title = request.getParameter("title");
            String description = request.getParameter("description");
            int categoryId = Integer.parseInt(request.getParameter("categoryId"));

            Part videoPart = request.getPart("videoFile");
            Part thumbPart = request.getPart("thumbnail");

            if (videoPart == null || videoPart.getSize() == 0) {
                session.setAttribute("error", "❗ Please choose a video file.");
                response.sendRedirect("uploadVideo");
                return;
            }

            // Generate unique filenames
            String videoFileName = UUID.randomUUID().toString() + getExtension(videoPart.getSubmittedFileName());
            String thumbFileName = (thumbPart != null && thumbPart.getSize() > 0)
                    ? UUID.randomUUID().toString() + getExtension(thumbPart.getSubmittedFileName())
                    : "";

            // Get real paths inside Tomcat
            String appPath = request.getServletContext().getRealPath("");
            Path videoUploadPath = Paths.get(appPath, VIDEO_DIR);
            Path thumbUploadPath = Paths.get(appPath, THUMB_DIR);

            // Create folders if not exist
            if (!Files.exists(videoUploadPath)) Files.createDirectories(videoUploadPath);
            if (!Files.exists(thumbUploadPath)) Files.createDirectories(thumbUploadPath);

            // Save video file
            Path videoTarget = videoUploadPath.resolve(videoFileName);
            try (InputStream videoIn = videoPart.getInputStream()) {
                Files.copy(videoIn, videoTarget, StandardCopyOption.REPLACE_EXISTING);
            }

            // Save thumbnail if exists
            Path thumbTarget = !thumbFileName.isEmpty() ? thumbUploadPath.resolve(thumbFileName) : null;
            if (thumbTarget != null) {
                try (InputStream thumbIn = thumbPart.getInputStream()) {
                    Files.copy(thumbIn, thumbTarget, StandardCopyOption.REPLACE_EXISTING);
                }
            }

            // Save video info to DB
            Video video = new Video();
            video.setChannelId(channelId);
            video.setCategoryId(categoryId);
            video.setTitle(title);
            video.setDescription(description);
            video.setVideoPath(videoFileName);
            video.setThumbnailPath(thumbFileName);
            video.setUploadTime(new Timestamp(System.currentTimeMillis()));
            video.setViewsCount(0);
            video.setLikesCount(0);
            video.setCommentsCount(0);
            VideoRepository videoRepo = new VideoRepository(conn);
            boolean saved = videoRepo.saveVideo(video);

            if (saved) {
                session.setAttribute("message", "✔ Video uploaded successfully!");
            } else {
                Files.deleteIfExists(videoTarget);
                if (thumbTarget != null) Files.deleteIfExists(thumbTarget);
                session.setAttribute("error", "❗ Failed to save video to DB.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error: " + e.getMessage());
        }

        response.sendRedirect("dashboard");
    }

    private static String getExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return (dot >= 0) ? filename.substring(dot).toLowerCase() : "";
    }
}
