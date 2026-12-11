package com.aracservis.model;

public class Admin extends BaseUser {
    public Admin(int id, String fullName, String email, String phone, String password) {
        super(id, fullName, email, phone, password, "ADMIN");
    }

    @Override
    public String getDashboardTitle() { return "Yönetici Paneli - " + fullName; }

    @Override
    public boolean canManageWorkOrders() { return true; }
}