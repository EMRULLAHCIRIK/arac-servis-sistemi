package com.aracservis.dao;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.BaseUser;
import com.aracservis.pattern.factory.UserFactory;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private Connection conn() { return DatabaseManager.getInstance().getConnection(); }

    public BaseUser login(String email, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapUser(rs);
        }
        return null;
    }

    public void createUser(BaseUser user) throws SQLException {
        user.validate();
        String sql = "INSERT INTO users (full_name, email, phone, password, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole());
            ps.executeUpdate();
        }
    }

    public void updateProfile(int userId, String fullName, String phone, String password) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, phone = ?, password = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, password);
            ps.setInt(4, userId);
            ps.executeUpdate();
        }
    }

    public List<BaseUser> findByRole(String role) throws SQLException {
        List<BaseUser> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY id DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapUser(rs));
        }
        return list;
    }

    public List<BaseUser> searchCustomers(String keyword) throws SQLException {
        List<BaseUser> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'CUSTOMER' AND (full_name LIKE ? OR phone LIKE ? OR email LIKE ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            String q = "%" + keyword + "%";
            ps.setString(1, q); ps.setString(2, q); ps.setString(3, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapUser(rs));
        }
        return list;
    }

    private BaseUser mapUser(ResultSet rs) throws SQLException {
        return UserFactory.createUser(
                rs.getString("role"), rs.getInt("id"), rs.getString("full_name"),
                rs.getString("email"), rs.getString("phone"), rs.getString("password")
        );
    }
}