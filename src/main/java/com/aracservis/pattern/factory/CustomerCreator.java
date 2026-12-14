package com.aracservis.pattern.factory;

import com.aracservis.model.BaseUser;
import com.aracservis.model.Customer;

public class CustomerCreator extends UserCreator {
    @Override
    protected BaseUser instantiate(int id, String fullName, String email, String phone, String password) {
        return new Customer(id, fullName, email, phone, password);
    }
}