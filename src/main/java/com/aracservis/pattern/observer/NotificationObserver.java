package com.aracservis.pattern.observer;

import com.aracservis.db.DatabaseManager;
import com.aracservis.model.WorkOrder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class NotificationObserver implements WorkOrderObserver {
    @Override
    public void onStatusChanged(WorkOrder workOrder, String newStatus) {
        String findCustomerSql = "SELECT customer_id, plate FROM vehicles WHERE id = ?";
        String insertSql = "INSERT INTO notifications (user_id, message) VALUES (?, ?)";
        try {
            Connection conn = DatabaseManager.getInstance().getConnection();
            try (PreparedStatement ps = conn.prepareStatement(findCustomerSql)) {
                ps.setInt(1, workOrder.getVehicleId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int customerId = rs.getInt("customer_id");
                    String plate = rs.getString("plate");
                    String msg = plate + " plakalı aracınızın #" + workOrder.getId() + " nolu iş emri durumu: " + newStatus;
                    try (PreparedStatement ins = conn.prepareStatement(insertSql)) {
                        ins.setInt(1, customerId);
                        ins.setString(2, msg);
                        ins.executeUpdate();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Bildirim kaydedilemedi: " + e.getMessage());
        }
    }
}