package com.aracservis.dao;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.WorkOrder;
import com.aracservis.pattern.builder.WorkOrderBuilder;
import com.aracservis.pattern.observer.HistoryObserver;
import com.aracservis.pattern.observer.NotificationObserver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WorkOrderDAO {
    private Connection conn() { return DatabaseManager.getInstance().getConnection(); }

    public void createWorkOrder(WorkOrder wo) throws SQLException {
        wo.validate();
        if (wo.getAppointmentId() != null) {
            try (PreparedStatement ps = conn().prepareStatement("SELECT status FROM appointments WHERE id = ?")) {
                ps.setInt(1, wo.getAppointmentId());
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    throw new IllegalArgumentException("Bağlı randevu bulunamadı!");
                }
                if ("CANCELLED".equalsIgnoreCase(rs.getString("status"))) {
                    throw new IllegalStateException("İptal edilmiş randevu için iş emri oluşturulamaz!");
                }
            }
            try (PreparedStatement ps = conn().prepareStatement("SELECT COUNT(*) FROM work_orders WHERE appointment_id = ?")) {
                ps.setInt(1, wo.getAppointmentId());
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new IllegalStateException("Bu randevu için zaten bir iş emri oluşturulmuş!");
                }
            }
        }

        String sql = "INSERT INTO work_orders (appointment_id, vehicle_id, staff_id, tasks, description, estimated_cost, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            if (wo.getAppointmentId() != null) ps.setInt(1, wo.getAppointmentId()); else ps.setNull(1, Types.INTEGER);
            ps.setInt(2, wo.getVehicleId());
            if (wo.getStaffId() != null) ps.setInt(3, wo.getStaffId()); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, wo.getTasks());
            ps.setString(5, wo.getDescription());
            ps.setDouble(6, wo.getEstimatedCost());
            ps.setString(7, wo.getStatus());
            ps.executeUpdate();
        }
    }

    public WorkOrder findById(int id) throws SQLException {
        String sql = "SELECT * FROM work_orders WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new WorkOrderBuilder()
                        .id(rs.getInt("id"))
                        .appointmentId(rs.getObject("appointment_id") != null ? rs.getInt("appointment_id") : null)
                        .vehicleId(rs.getInt("vehicle_id"))
                        .staffId(rs.getObject("staff_id") != null ? rs.getInt("staff_id") : null)
                        .tasks(rs.getString("tasks"))
                        .description(rs.getString("description"))
                        .estimatedCost(rs.getDouble("estimated_cost"))
                        .status(rs.getString("status"))
                        .build();
            }
        }
        return null;
    }

    public void advanceState(int workOrderId, boolean cancel) throws SQLException {
        WorkOrder wo = findById(workOrderId);
        if (wo == null) throw new IllegalArgumentException("İş emri bulunamadı.");
        wo.addObserver(new NotificationObserver());
        wo.addObserver(new HistoryObserver());

        if (cancel) wo.cancelOrder();
        else wo.nextStatus();

        String sql = "UPDATE work_orders SET status = ?, completed_at = CASE WHEN ? = 'TAMAMLANDI' THEN CURRENT_TIMESTAMP ELSE completed_at END WHERE id = ?";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setString(1, wo.getStatus());
            ps.setString(2, wo.getStatus());
            ps.setInt(3, workOrderId);
            ps.executeUpdate();
        }
    }

    public List<String[]> findDetailed(int customerId) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = """
            SELECT w.id, v.plate, COALESCE(u.full_name, '-') AS staff_name, w.tasks, w.estimated_cost, w.status, w.created_at
            FROM work_orders w
            JOIN vehicles v ON v.id = w.vehicle_id
            LEFT JOIN users u ON u.id = w.staff_id
            WHERE (? = 0 OR v.customer_id = ?)
            ORDER BY w.id DESC
        """;
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, customerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new String[]{
                        String.valueOf(rs.getInt("id")), rs.getString("plate"), rs.getString("staff_name"),
                        rs.getString("tasks"), rs.getDouble("estimated_cost") + " TL", rs.getString("status"), rs.getString("created_at")
                });
            }
        }
        return rows;
    }

    public List<String[]> getNotifications(int userId) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT message, created_at FROM notifications WHERE user_id = ? ORDER BY id DESC";
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new String[]{rs.getString("message"), rs.getString("created_at")});
            }
        }
        return rows;
    }
}