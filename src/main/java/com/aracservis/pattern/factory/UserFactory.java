package com.aracservis.pattern.factory;

import com.aracservis.model.Admin;
import com.aracservis.model.BaseUser;
import com.aracservis.model.Customer;
import com.aracservis.model.ServiceStaff;

public class UserFactory {
    public static BaseUser createUser(String role, int id, String fullName, String email, String phone, String password) {
        if (role == null) {
            throw new IllegalArgumentException("Kullanıcı rolü boş olamaz.");
        }
        return switch (role.toUpperCase()) {
            case "CUSTOMER" -> new Customer(id, fullName, email, phone, password);
            case "STAFF" -> new ServiceStaff(id, fullName, email, phone, password);
            case "ADMIN" -> new Admin(id, fullName, email, phone, password);
            default -> throw new IllegalArgumentException("Bilinmeyen kullanıcı rolü: " + role);
        };
    }
}