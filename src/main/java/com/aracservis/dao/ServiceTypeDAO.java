package com.aracservis.dao;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.ServiceType;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceTypeDAO {
    private Connection conn() { return DatabaseManager.getInstance().getConnection(); }

    public List<ServiceType> findAll() throws SQLException {
        List<ServiceType> list = new ArrayList<>();
        try (Statement st = conn().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM service_types ORDER BY name")) {
            while (rs.next()) {
                list.add(new ServiceType(rs.getInt("id"), rs.getString("name"), rs.getDouble("base_price")));
            }
        }
        return list;
    }

    public void add(ServiceType type) throws SQLException {
        type.validate();
        String sql = "INSERT INTO service_types (name, base_price) VALUES (?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, type.getName());
            ps.setDouble(2, type.getBasePrice());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM service_types WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}