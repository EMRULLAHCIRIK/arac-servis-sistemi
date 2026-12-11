package com.aracservis.pattern.state;

import com.aracservis.model.WorkOrder;

public class CompletedState implements WorkOrderState {
    @Override public String getStatusName() { return "TAMAMLANDI"; }
    @Override public void next(WorkOrder order) { order.setState(new DeliveredState()); }
    @Override public void cancel(WorkOrder order) {
        throw new IllegalStateException("Tamamlanmış iş emri iptal edilemez.");
    }
}