package com.youtube.repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.youtube.model.User;

public class UserRepository {
    private Connection conn;

    public UserRepository(Connection conn) {
        this.conn = conn;
    }

    // 1️⃣ Save user
    public boolean saveUser(User user) throws SQLException {
        String sql = "INSERT INTO users(name, email, password, phone) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getPhone());
            int row = ps.executeUpdate();
            return row > 0;
        }
    }

    // 2️⃣ Check if email exists
    public boolean isEmailExist(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    // 3️⃣ Get user by email and password
    public User getUserByEmailAndPassword(String email, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE email=? AND password=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) return extractUser(rs);
            }
        }
        return null;
    }

    // 4️⃣ Get user by ID
    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) return extractUser(rs);
            }
        }
        return null;
    }

    // 5️⃣ Update profile (name, email, phone)
    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET name=?, email=?, phone=? WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setInt(4, user.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    // 6️⃣ Update profile picture (BLOB)
    public boolean updateProfilePicture(int userId, byte[] profilePicture) throws SQLException {
        String sql = "UPDATE users SET profile_picture=? WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBytes(1, profilePicture);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // 7️⃣ Get all users (Admin function)
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(extractUser(rs));
            }
        }
        return users;
    }

    // 8️⃣ Get user by email only
    public User getUserByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) return extractUser(rs);
            }
        }
        return null;
    }

    // 9️⃣ Search users by name
    public List<User> searchUsersByName(String name) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE name LIKE ? ORDER BY name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(extractUser(rs));
                }
            }
        }
        return users;
    }

    // 🔟 Update user with password
    public boolean updateUserWithPassword(User user) throws SQLException {
        String sql = "UPDATE users SET name=?, email=?, phone=?, password=? WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPassword());
            ps.setInt(5, user.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    // 1️⃣1️⃣ Change password only
    public boolean changePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password=? WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // 1️⃣2️⃣ Delete user by ID
    public boolean deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // 1️⃣3️⃣ Count total users
    public int countTotalUsers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if(rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // 1️⃣4️⃣ Get users with pagination
    public List<User> getUsersWithPagination(int offset, int limit) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY user_id DESC LIMIT ? OFFSET ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ps.setInt(2, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(extractUser(rs));
                }
            }
        }
        return users;
    }

    // 1️⃣5️⃣ Update user status (if you have status column)
    public boolean updateUserStatus(int userId, String status) throws SQLException {
        String sql = "UPDATE users SET status=? WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // 1️⃣6️⃣ Check if phone exists
    public boolean isPhoneExist(String phone) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE phone=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    // 1️⃣7️⃣ Update user without password (for profile updates)
    public boolean updateUserProfile(User user) throws SQLException {
        String sql = "UPDATE users SET name=?, phone=? WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getName());
            ps.setString(2, user.getPhone());
            ps.setInt(3, user.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    // 1️⃣8️⃣ Get users created in last N days
    public List<User> getRecentUsers(int days) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE created_at >= DATE_SUB(NOW(), INTERVAL ? DAY) ORDER BY created_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(extractUser(rs));
                }
            }
        }
        return users;
    }

    // 1️⃣9️⃣ Verify old password before changing
    public boolean verifyPassword(int userId, String oldPassword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE user_id=? AND password=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, oldPassword);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    // 2️⃣0️⃣ Get user by ID without password (for public profile)
    public User getUserByIdPublic(int userId) throws SQLException {
        String sql = "SELECT user_id, name, email, phone, profile_picture, created_at FROM users WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    User u = new User();
                    u.setUserId(rs.getInt("user_id"));
                    u.setName(rs.getString("name"));
                    u.setEmail(rs.getString("email"));
                    u.setPhone(rs.getString("phone"));
                    u.setProfilePicture(rs.getBytes("profile_picture"));
                    u.setCreatedAt(rs.getTimestamp("created_at"));
                    // Password not included for security
                    return u;
                }
            }
        }
        return null;
    }

    // Helper method to extract user from ResultSet
    private User extractUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setPhone(rs.getString("phone"));
        u.setProfilePicture(rs.getBytes("profile_picture"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        return u;
    }
}