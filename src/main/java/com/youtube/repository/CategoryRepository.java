package com.youtube.repository;

import com.youtube.model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {
    private Connection conn;

    public CategoryRepository(Connection conn) {
        this.conn = conn;
    }

    public List<Category> getAllCategories() throws SQLException {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT * FROM category";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Category c = new Category();
                c.setCatId(rs.getInt("cat_id"));
                c.setCatName(rs.getString("cat_name"));
                list.add(c);
            }
        }
        return list;
    }
}
