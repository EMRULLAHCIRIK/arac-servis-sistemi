package com.aracservis.pattern.state;

import com.aracservis.model.WorkOrder;

public class CancelledState implements WorkOrderState {
    @Override public String getStatusName() { return "IPTAL_EDILDI"; }
    @Override public void next(WorkOrder order) {
        throw new IllegalStateException("İptal edilmiş iş emri ilerletilemez.");
    }
    @Override public void cancel(WorkOrder order) {
        throw new IllegalStateException("İş emri zaten iptal edilmiş.");
    }
}