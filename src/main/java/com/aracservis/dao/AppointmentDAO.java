package com.aracservis.dao;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.Appointment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {
    private Connection conn() { return DatabaseManager.getInstance().getConnection(); }

    public void createAppointment(Appointment a) throws SQLException {
        a.validate();
        // İş kuralı: Aynı araç için aynı tarihte çakışan aktif randevu engellenir
        String checkSql = "SELECT COUNT(*) FROM appointments WHERE vehicle_id = ? AND appointment_date = ? AND status != 'CANCELLED'";
        try (PreparedStatement check = conn().prepareStatement(checkSql)) {
            check.setInt(1, a.getVehicleId());
            check.setString(2, a.getAppointmentDate());
            ResultSet rs = check.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                throw new IllegalArgumentException("Bu araç için seçilen tarih/saatte zaten aktif bir randevu var!");
            }
        }
        String sql = "INSERT INTO appointments (vehicle_id, service_type_id, appointment_date, description, status) VALUES (?, ?, ?, ?, 'PENDING')";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, a.getVehicleId());
            ps.setInt(2, a.getServiceTypeId());
            ps.setString(3, a.getAppointmentDate());
            ps.setString(4, a.getDescription());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int appointmentId, String status) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, appointmentId);
            ps.executeUpdate();
        }
    }

    public List<String[]> findDetailed(int customerId, String filter) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = """
            SELECT a.id, v.plate, s.name AS service_name, a.appointment_date, a.description, a.status, v.id AS vehicle_id, s.base_price
            FROM appointments a
            JOIN vehicles v ON v.id = a.vehicle_id
            JOIN service_types s ON s.id = a.service_type_id
            WHERE (? = 0 OR v.customer_id = ?)
              AND (v.plate LIKE ? OR s.name LIKE ? OR a.appointment_date LIKE ?)
            ORDER BY a.id DESC
        """;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            String q = "%" + (filter == null ? "" : filter.trim()) + "%";
            ps.setInt(1, customerId);
            ps.setInt(2, customerId);
            ps.setString(3, q); ps.setString(4, q); ps.setString(5, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new String[]{
                        String.valueOf(rs.getInt("id")), rs.getString("plate"), rs.getString("service_name"),
                        rs.getString("appointment_date"), rs.getString("description"), rs.getString("status"),
                        String.valueOf(rs.getInt("vehicle_id")), String.valueOf(rs.getDouble("base_price"))
                });
            }
        }
        return rows;
    }
}