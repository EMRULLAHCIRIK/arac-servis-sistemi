package com.aracservis.pattern.state;

import com.aracservis.model.WorkOrder;

public interface WorkOrderState {
    String getStatusName();
    void next(WorkOrder order);
    void cancel(WorkOrder order);
}