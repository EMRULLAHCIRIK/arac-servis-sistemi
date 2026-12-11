package com.aracservis.model;

public class ServiceStaff extends BaseUser {
    public ServiceStaff(int id, String fullName, String email, String phone, String password) {
        super(id, fullName, email, phone, password, "STAFF");
    }

    @Override
    public String getDashboardTitle() { return "Servis Personeli Paneli - " + fullName; }

    @Override
    public boolean canManageWorkOrders() { return true; }
}