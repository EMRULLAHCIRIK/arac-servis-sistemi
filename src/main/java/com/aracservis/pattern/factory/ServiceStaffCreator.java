package com.aracservis.pattern.factory;

import com.aracservis.model.BaseUser;
import com.aracservis.model.ServiceStaff;

public class ServiceStaffCreator extends UserCreator {
    @Override
    protected BaseUser instantiate(int id, String fullName, String email, String phone, String password) {
        return new ServiceStaff(id, fullName, email, phone, password);
    }
}