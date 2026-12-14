public void createWorkOrder(WorkOrder wo) throws SQLException {
    wo.validate();
    if (wo.getAppointmentId() != null) {
        // 1. Randevu iptal edilmiş mi kontrolü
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
        // 2. Aynı randevudan daha önce iş emri açılmış mı kontrolü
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