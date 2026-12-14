package com.aracservis.dao;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.Appointment;
import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final int MAX_HOURLY_CAPACITY = 3;

    private Connection conn() { return DatabaseManager.getInstance().getConnection(); }

    private LocalDateTime parseAndValidateDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) {
            throw new IllegalArgumentException("Randevu tarihi boş olamaz (Örn: 2026-12-20 14:30).");
        }
        LocalDateTime dt;
        try {
            dt = LocalDateTime.parse(dateStr.trim(), DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Geçersiz tarih formatı! 'yyyy-MM-dd HH:mm' formatında geçerli bir tarih giriniz (Örn: 2026-12-20 14:30).");
        }
        if (dt.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Geçmiş bir tarih veya saate randevu alınamaz!");
        }
        return dt;
    }

    private void checkConflictAndCapacity(int vehicleId, LocalDateTime targetDate, int excludeAppointmentId) throws SQLException {
        // 1. Aynı araca ±60 dakika içinde çakışan aktif randevu kontrolü
        String vehicleSql = "SELECT id, appointment_date FROM appointments WHERE vehicle_id = ? AND status != 'CANCELLED' AND id != ?";
        try (PreparedStatement ps = conn().prepareStatement(vehicleSql)) {
            ps.setInt(1, vehicleId);
            ps.setInt(2, excludeAppointmentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                try {
                    LocalDateTime existing = LocalDateTime.parse(rs.getString("appointment_date").trim(), DATE_FMT);
                    long diffMinutes = Math.abs(Duration.between(existing, targetDate).toMinutes());
                    if (diffMinutes < 60) {
                        throw new IllegalArgumentException("Bu araç için seçilen saate yakın (" + rs.getString("appointment_date") + ") başka bir aktif randevu var!");
                    }
                } catch (DateTimeParseException ignored) { }
            }
        }

        // 2. Saatlik servis kapasite kontrolü (aynı saat diliminde en fazla MAX_HOURLY_CAPACITY randevu)
        String hourPrefix = targetDate.format(DateTimeFormatter.ofPattern("uuuu-MM-dd HH")) + "%";
        String capSql = "SELECT COUNT(*) FROM appointments WHERE appointment_date LIKE ? AND status != 'CANCELLED' AND id != ?";
        try (PreparedStatement ps = conn().prepareStatement(capSql)) {
            ps.setString(1, hourPrefix);
            ps.setInt(2, excludeAppointmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) >= MAX_HOURLY_CAPACITY) {
                throw new IllegalArgumentException("Seçilen saat diliminde servis kapasitesi dolu (Saatlik maks. " + MAX_HOURLY_CAPACITY + " randevu).");
            }
        }
    }

    public void createAppointment(Appointment a) throws SQLException {
        a.validate();
        LocalDateTime targetDate = parseAndValidateDate(a.getAppointmentDate());
        checkConflictAndCapacity(a.getVehicleId(), targetDate, -1);

        String sql = "INSERT INTO appointments (vehicle_id, service_type_id, appointment_date, description, status) VALUES (?, ?, ?, ?, 'PENDING')";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, a.getVehicleId());
            ps.setInt(2, a.getServiceTypeId());
            ps.setString(3, targetDate.format(DATE_FMT));
            ps.setString(4, a.getDescription());
            ps.executeUpdate();
        }
    }

    public void updateStatus(int appointmentId, String newStatus) throws SQLException {
        String currentStatus = null;
        try (PreparedStatement check = conn().prepareStatement("SELECT status FROM appointments WHERE id = ?")) {
            check.setInt(1, appointmentId);
            ResultSet rs = check.executeQuery();
            if (rs.next()) currentStatus = rs.getString("status");
        }
        if (currentStatus == null) {
            throw new IllegalArgumentException("Randevu bulunamadı.");
        }
        if ("CANCELLED".equalsIgnoreCase(currentStatus)) {
            throw new IllegalStateException("İptal edilmiş bir randevunun durumu değiştirilemez veya tekrar onaylanamaz!");
        }
        if ("CANCELLED".equalsIgnoreCase(newStatus)) {
            try (PreparedStatement ps = conn().prepareStatement(
                    "SELECT COUNT(*) FROM work_orders WHERE appointment_id = ? AND status != 'IPTAL_EDILDI'")) {
                ps.setInt(1, appointmentId);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalStateException("Aktif iş emri olan randevu iptal edilemez!");
                }
            }
        }

        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, appointmentId);
            ps.executeUpdate();
        }
    }

    public void updateAppointmentDate(int appointmentId, String newDateStr) throws SQLException {
        LocalDateTime newDate = parseAndValidateDate(newDateStr);
        int vehicleId = -1;
        String status = null;
        try (PreparedStatement ps = conn().prepareStatement("SELECT vehicle_id, status FROM appointments WHERE id = ?")) {
            ps.setInt(1, appointmentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                vehicleId = rs.getInt("vehicle_id");
                status = rs.getString("status");
            }
        }
        if (vehicleId == -1) throw new IllegalArgumentException("Randevu bulunamadı.");
        if ("CANCELLED".equalsIgnoreCase(status)) throw new IllegalStateException("İptal edilmiş randevunun tarihi güncellenemez!");

        checkConflictAndCapacity(vehicleId, newDate, appointmentId);

        try (PreparedStatement ps = conn().prepareStatement("UPDATE appointments SET appointment_date = ? WHERE id = ?")) {
            ps.setString(1, newDate.format(DATE_FMT));
            ps.setInt(2, appointmentId);
            ps.executeUpdate();
        }
    }

    public List<String[]> findDetailed(int customerId, String filter) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = """
            SELECT a.id, v.plate, s.name AS service_name, a.appointment_date, a.description, a.status, v.id AS vehicle_id, s.base_price, u.full_name AS customer_name
            FROM appointments a
            JOIN vehicles v ON v.id = a.vehicle_id
            JOIN users u ON u.id = v.customer_id
            JOIN service_types s ON s.id = a.service_type_id
            WHERE (? = 0 OR v.customer_id = ?)
              AND (v.plate LIKE ? OR s.name LIKE ? OR a.appointment_date LIKE ? OR u.full_name LIKE ?)
            ORDER BY a.id DESC
        """;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            String q = "%" + (filter == null ? "" : filter.trim()) + "%";
            ps.setInt(1, customerId);
            ps.setInt(2, customerId);
            ps.setString(3, q);
            ps.setString(4, q);
            ps.setString(5, q);
            ps.setString(6, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new String[]{
                        String.valueOf(rs.getInt("id")), rs.getString("plate"), rs.getString("service_name"),
                        rs.getString("appointment_date"), rs.getString("description"), rs.getString("status"),
                        String.valueOf(rs.getInt("vehicle_id")), String.valueOf(rs.getDouble("base_price")),
                        rs.getString("customer_name")
                });
            }
        }
        return rows;
    }
}