package com.aracservis.pattern.factory;

import com.aracservis.model.Admin;
import com.aracservis.model.BaseUser;

public class AdminCreator extends UserCreator {
    @Override
    protected BaseUser instantiate(int id, String fullName, String email, String phone, String password) {
        return new Admin(id, fullName, email, phone, password);
    }
}