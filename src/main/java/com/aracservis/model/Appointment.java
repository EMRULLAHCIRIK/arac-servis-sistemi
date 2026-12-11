package com.aracservis.model;

public class Appointment extends BaseEntity {
    private int vehicleId;
    private int serviceTypeId;
    private String appointmentDate;
    private String description;
    private String status;

    public Appointment(int id, int vehicleId, int serviceTypeId, String appointmentDate, String description, String status) {
        this.id = id;
        this.vehicleId = vehicleId;
        this.serviceTypeId = serviceTypeId;
        this.appointmentDate = appointmentDate;
        this.description = description;
        this.status = status;
    }

    @Override
    public void validate() {
        if (vehicleId <= 0) throw new IllegalArgumentException("Araç seçilmelidir.");
        if (appointmentDate == null || appointmentDate.isBlank()) throw new IllegalArgumentException("Randevu tarihi boş olamaz.");
    }

    public int getVehicleId() { return vehicleId; }
    public int getServiceTypeId() { return serviceTypeId; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}