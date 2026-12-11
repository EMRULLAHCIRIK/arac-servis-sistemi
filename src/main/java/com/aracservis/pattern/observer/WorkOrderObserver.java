package com.aracservis.pattern.observer;

import com.aracservis.model.WorkOrder;

public interface WorkOrderObserver {
    void onStatusChanged(WorkOrder workOrder, String newStatus);
}