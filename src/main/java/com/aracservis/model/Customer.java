package com.aracservis.model;

public class Customer extends BaseUser {
    public Customer(int id, String fullName, String email, String phone, String password) {
        super(id, fullName, email, phone, password, "CUSTOMER");
    }

    @Override
    public String getDashboardTitle() { return "Müşteri Paneli - " + fullName; }

    @Override
    public boolean canManageWorkOrders() { return false; }
}