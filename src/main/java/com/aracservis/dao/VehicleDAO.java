package com.aracservis.dao;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.Vehicle;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {
    private Connection conn() { return DatabaseManager.getInstance().getConnection(); }

    private void validateVehicleFields(Vehicle v) {
        v.validate();
        if (v.getPlate() == null || v.getPlate().isBlank())
            throw new IllegalArgumentException("Plaka boş olamaz!");
        if (v.getBrand() == null || v.getBrand().isBlank())
            throw new IllegalArgumentException("Marka boş olamaz!");
        if (v.getModel() == null || v.getModel().isBlank())
            throw new IllegalArgumentException("Model boş olamaz!");
        if (v.getModelYear() < 1950 || v.getModelYear() > 2030)
            throw new IllegalArgumentException("Geçerli bir model yılı giriniz (1950-2030).");
        if (v.getMileage() < 0)
            throw new IllegalArgumentException("Kilometre negatif olamaz!");
    }

    public void addVehicle(Vehicle v) throws SQLException {
        validateVehicleFields(v);
        String sql = "INSERT INTO vehicles (customer_id, plate, brand, model, model_year, mileage) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, v.getCustomerId());
            ps.setString(2, v.getPlate().toUpperCase().trim());
            ps.setString(3, v.getBrand().trim());
            ps.setString(4, v.getModel().trim());
            ps.setInt(5, v.getModelYear());
            ps.setInt(6, v.getMileage());
            ps.executeUpdate();
        }
    }

    public void updateVehicle(Vehicle v) throws SQLException {
        validateVehicleFields(v);
        String sql = "UPDATE vehicles SET plate = ?, brand = ?, model = ?, model_year = ?, mileage = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, v.getPlate().toUpperCase().trim());
            ps.setString(2, v.getBrand().trim());
            ps.setString(3, v.getModel().trim());
            ps.setInt(4, v.getModelYear());
            ps.setInt(5, v.getMileage());
            ps.setInt(6, v.getId());
            ps.executeUpdate();
        }
    }

    public void updateMileage(int vehicleId, int mileage) throws SQLException {
        if (mileage < 0) throw new IllegalArgumentException("Kilometre negatif olamaz!");
        String sql = "UPDATE vehicles SET mileage = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, mileage);
            ps.setInt(2, vehicleId);
            ps.executeUpdate();
        }
    }

    public void deleteVehicle(int vehicleId) throws SQLException {
        deleteVehicle(vehicleId, 0);
    }

    public void deleteVehicle(int vehicleId, int ownerCustomerId) throws SQLException {
        // 1. Sahiplik kontrolü (müşteri sadece kendi aracını silebilir)
        if (ownerCustomerId > 0) {
            try (PreparedStatement ps = conn().prepareStatement("SELECT customer_id FROM vehicles WHERE id = ?")) {
                ps.setInt(1, vehicleId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) throw new IllegalArgumentException("Araç bulunamadı.");
                if (rs.getInt("customer_id") != ownerCustomerId) {
                    throw new SecurityException("Başkasına ait bir aracı silemezsiniz!");
                }
            }
        }

        // 2. İş emri veya servis geçmişi olan aracın silinmesini engelle
        try (PreparedStatement ps = conn().prepareStatement("SELECT COUNT(*) FROM work_orders WHERE vehicle_id = ?")) {
            ps.setInt(1, vehicleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                throw new IllegalStateException("Bu araca ait iş emirleri bulunduğu için araç silinemez!");
            }
        }
        try (PreparedStatement ps = conn().prepareStatement("SELECT COUNT(*) FROM service_history WHERE vehicle_id = ?")) {
            ps.setInt(1, vehicleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                throw new IllegalStateException("Bu araca ait bakım geçmişi bulunduğu için araç silinemez!");
            }
        }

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