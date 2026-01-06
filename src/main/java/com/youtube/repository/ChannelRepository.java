package com.youtube.repository;

import com.youtube.model.Channel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChannelRepository {
    private Connection conn;

    public ChannelRepository(Connection conn) {
        this.conn = conn;
    }

    public boolean createChannel(Channel channel) throws SQLException {
        String sql = "INSERT INTO channels(user_id, channel_name, description) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, channel.getUserId());
            ps.setString(2, channel.getChannelName());
            ps.setString(3, channel.getDescription());

            int row = ps.executeUpdate();
            if(row > 0){
                try(ResultSet rs = ps.getGeneratedKeys()){
                    if(rs.next()) channel.setChannelId(rs.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // Get channel by user
    public Channel getChannelByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM channels WHERE user_id=?";
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, userId);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    Channel c = new Channel();
                    c.setChannelId(rs.getInt("channel_id"));
                    c.setUserId(rs.getInt("user_id"));
                    c.setChannelName(rs.getString("channel_name"));
                    c.setDescription(rs.getString("description"));
                    c.setTotalViews(rs.getInt("total_views"));
                    c.setSubscribersCount(rs.getInt("subscribers_count"));
                    c.setCreatedAt(rs.getTimestamp("created_at"));
                    return c;
                }
            }
        }
        return null;
    }

    // Get all channels for a user
    public List<Channel> getChannelsByUserId(int userId) throws SQLException {
        List<Channel> list = new ArrayList<>();
        String sql = "SELECT * FROM channels WHERE user_id=?";
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, userId);
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    Channel c = new Channel();
                    c.setChannelId(rs.getInt("channel_id"));
                    c.setUserId(rs.getInt("user_id"));
                    c.setChannelName(rs.getString("channel_name"));
                    c.setDescription(rs.getString("description"));
                    c.setTotalViews(rs.getInt("total_views"));
                    c.setSubscribersCount(rs.getInt("subscribers_count"));
                    c.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    // Get only channel ID
    public int getChannelIdByUserId(int userId) throws SQLException {
        Channel c = getChannelByUserId(userId);
        return c != null ? c.getChannelId() : 0;
    }
    public boolean isUserHasChannel(int userId) throws Exception {
        String sql = "SELECT COUNT(*) FROM channels WHERE user_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;  // true = already has channel
                }
            }
        }
        return false;
    }
}
