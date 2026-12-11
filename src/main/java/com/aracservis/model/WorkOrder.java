package com.aracservis.model;

import com.aracservis.pattern.observer.WorkOrderObserver;
import com.aracservis.pattern.state.*;
import java.util.ArrayList;
import java.util.List;

public class WorkOrder extends BaseEntity {
    private Integer appointmentId;
    private int vehicleId;
    private Integer staffId;
    private String tasks;
    private String description;
    private double estimatedCost;
    private WorkOrderState state;
    private final List<WorkOrderObserver> observers = new ArrayList<>();

    public WorkOrder(int id, Integer appointmentId, int vehicleId, Integer staffId,
                     String tasks, String description, double estimatedCost, String statusName) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.vehicleId = vehicleId;
        this.staffId = staffId;
        this.tasks = tasks;
        this.description = description;
        this.estimatedCost = estimatedCost;
        this.state = resolveState(statusName);
    }

    private WorkOrderState resolveState(String statusName) {
        if (statusName == null) return new PendingState();
        return switch (statusName) {
            case "ISLEME_ALINDI" -> new AcceptedState();
            case "DEVAM_EDIYOR" -> new InProgressState();
            case "TAMAMLANDI" -> new CompletedState();
            case "TESLIM_EDILDI" -> new DeliveredState();
            case "IPTAL_EDILDI" -> new CancelledState();
            default -> new PendingState();
        };
    }

    public void addObserver(WorkOrderObserver observer) { observers.add(observer); }

    public void setState(WorkOrderState newState) {
        this.state = newState;
        for (WorkOrderObserver obs : observers) {
            obs.onStatusChanged(this, newState.getStatusName());
        }
    }

    public void nextStatus() { state.next(this); }
    public void cancelOrder() { state.cancel(this); }
    public String getStatus() { return state.getStatusName(); }

    @Override
    public void validate() {
        if (vehicleId <= 0) throw new IllegalArgumentException("Araç seçilmelidir.");
        if (tasks == null || tasks.isBlank()) throw new IllegalArgumentException("Yapılacak işlemler boş olamaz.");
        if (estimatedCost < 0) throw new IllegalArgumentException("Maliyet negatif olamaz.");
    }

    public Integer getAppointmentId() { return appointmentId; }
    public int getVehicleId() { return vehicleId; }
    public Integer getStaffId() { return staffId; }
    public String getTasks() { return tasks; }
    public String getDescription() { return description; }
    public double getEstimatedCost() { return estimatedCost; }
}