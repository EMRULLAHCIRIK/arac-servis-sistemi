package com.aracservis.pattern.state;

import com.aracservis.model.WorkOrder;

public class PendingState implements WorkOrderState {
    @Override public String getStatusName() { return "BEKLIYOR"; }
    @Override public void next(WorkOrder order) { order.setState(new AcceptedState()); }
    @Override public void cancel(WorkOrder order) { order.setState(new CancelledState()); }
}