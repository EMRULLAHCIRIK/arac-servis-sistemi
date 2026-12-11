package com.aracservis.pattern.builder;

import com.aracservis.model.WorkOrder;

public class WorkOrderBuilder {
    private int id;
    private Integer appointmentId;
    private int vehicleId;
    private Integer staffId;
    private String tasks;
    private String description = "";
    private double estimatedCost;
    private String status = "BEKLIYOR";

    public WorkOrderBuilder id(int id) { this.id = id; return this; }
    public WorkOrderBuilder appointmentId(Integer appointmentId) { this.appointmentId = appointmentId; return this; }
    public WorkOrderBuilder vehicleId(int vehicleId) { this.vehicleId = vehicleId; return this; }
    public WorkOrderBuilder staffId(Integer staffId) { this.staffId = staffId; return this; }
    public WorkOrderBuilder tasks(String tasks) { this.tasks = tasks; return this; }
    public WorkOrderBuilder description(String description) { this.description = description; return this; }
    public WorkOrderBuilder estimatedCost(double estimatedCost) { this.estimatedCost = estimatedCost; return this; }
    public WorkOrderBuilder status(String status) { this.status = status; return this; }

    public WorkOrder build() {
        WorkOrder order = new WorkOrder(id, appointmentId, vehicleId, staffId, tasks, description, estimatedCost, status);
        order.validate();
        return order;
    }
}