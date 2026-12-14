package com.aracservis.pattern.factory;

import com.aracservis.model.BaseUser;

public abstract class UserCreator {
    // Factory Method
    protected abstract BaseUser instantiate(int id, String fullName, String email, String phone, String password);

    public BaseUser createAndValidate(int id, String fullName, String email, String phone, String password) {
        BaseUser user = instantiate(id, fullName, email, phone, password);
        user.validate();
        return user;
    }
}