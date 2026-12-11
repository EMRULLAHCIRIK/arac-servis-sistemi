package com.aracservis.pattern.state;

import com.aracservis.model.WorkOrder;

public class AcceptedState implements WorkOrderState {
    @Override public String getStatusName() { return "ISLEME_ALINDI"; }
    @Override public void next(WorkOrder order) { order.setState(new InProgressState()); }
    @Override public void cancel(WorkOrder order) { order.setState(new CancelledState()); }
}