package com.aracservis.pattern.state;

import com.aracservis.model.WorkOrder;

public class InProgressState implements WorkOrderState {
    @Override public String getStatusName() { return "DEVAM_EDIYOR"; }
    @Override public void next(WorkOrder order) { order.setState(new CompletedState()); }
    @Override public void cancel(WorkOrder order) { order.setState(new CancelledState()); }
}