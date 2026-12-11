package com.aracservis.pattern.observer;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.WorkOrder;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class HistoryObserver implements WorkOrderObserver {
    @Override
    public void onStatusChanged(WorkOrder workOrder, String newStatus) {
        if (!"TAMAMLANDI".equals(newStatus)) return;
        String sql = "INSERT INTO service_history (vehicle_id, work_order_id, summary, total_cost) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, workOrder.getVehicleId());
                ps.setInt(2, workOrder.getId());
                ps.setString(3, workOrder.getTasks());
                ps.setDouble(4, workOrder.getEstimatedCost());
                ps.executeUpdate();
            }
        } catch (Exception e) {
            System.err.println("Servis geçmişi kaydedilemedi: " + e.getMessage());
        }
    }
}