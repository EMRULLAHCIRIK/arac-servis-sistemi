package com.aracservis.dao;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.Vehicle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {
    private Connection conn() { return DatabaseManager.getInstance().getConnection(); }

    public void addVehicle(Vehicle v) throws SQLException {
        v.validate();
        String sql = "INSERT INTO vehicles (customer_id, plate, brand, model, model_year, mileage) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, v.getCustomerId());
            ps.setString(2, v.getPlate().toUpperCase().trim());
            ps.setString(3, v.getBrand());
            ps.setString(4, v.getModel());
            ps.setInt(5, v.getModelYear());
            ps.setInt(6, v.getMileage());
            ps.executeUpdate();
        }
    }

    public void updateMileage(int vehicleId, int mileage) throws SQLException {
        String sql = "UPDATE vehicles SET mileage = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, mileage);
            ps.setInt(2, vehicleId);
            ps.executeUpdate();
        }
    }

    public void deleteVehicle(int vehicleId) throws SQLException {
        try (PreparedStatement ps = conn().prepareStatement("DELETE FROM vehicles WHERE id = ?")) {
            ps.setInt(1, vehicleId);
            ps.executeUpdate();
        }
    }

    public List<Vehicle> findByCustomer(int customerId) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE customer_id = ? ORDER BY id DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapVehicle(rs));
        }
        return list;
    }

    public List<Vehicle> findAll(String plateFilter) throws SQLException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles WHERE plate LIKE ? ORDER BY id DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, "%" + (plateFilter == null ? "" : plateFilter.trim()) + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapVehicle(rs));
        }
        return list;
    }

    public List<String[]> getServiceHistory(int customerId) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = """
            SELECT v.plate, h.summary, h.total_cost, h.completed_at
            FROM service_history h
            JOIN vehicles v ON v.id = h.vehicle_id
            WHERE (? = 0 OR v.customer_id = ?)
            ORDER BY h.id DESC
        """;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new String[]{
                        rs.getString("plate"), rs.getString("summary"),
                        rs.getDouble("total_cost") + " TL", rs.getString("completed_at")
                });
            }
        }
        return rows;
    }

    private Vehicle mapVehicle(ResultSet rs) throws SQLException {
        return new Vehicle(
                rs.getInt("id"), rs.getInt("customer_id"), rs.getString("plate"),
                rs.getString("brand"), rs.getString("model"), rs.getInt("model_year"), rs.getInt("mileage")
        );
    }
}