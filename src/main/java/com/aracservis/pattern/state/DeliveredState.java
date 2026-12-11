package com.aracservis.pattern.state;

import com.aracservis.model.WorkOrder;

public class DeliveredState implements WorkOrderState {
    @Override public String getStatusName() { return "TESLIM_EDILDI"; }
    @Override public void next(WorkOrder order) {
        throw new IllegalStateException("Araç zaten teslim edildi.");
    }
    @Override public void cancel(WorkOrder order) {
        throw new IllegalStateException("Teslim edilmiş iş emri iptal edilemez.");
    }
}