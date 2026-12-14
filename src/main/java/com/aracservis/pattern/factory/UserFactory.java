package com.aracservis.pattern.factory;

import com.aracservis.model.BaseUser;

public class UserFactory {
    public static UserCreator getCreator(String role) {
        if (role == null) throw new IllegalArgumentException("Kullanıcı rolü boş olamaz.");
        return switch (role.toUpperCase()) {
            case "CUSTOMER" -> new CustomerCreator();
            case "STAFF" -> new ServiceStaffCreator();
            case "ADMIN" -> new AdminCreator();
            default -> throw new IllegalArgumentException("Bilinmeyen kullanıcı rolü: " + role);
        };
    }

    public static BaseUser createUser(String role, int id, String fullName, String email, String phone, String password) {
        return getCreator(role).createAndValidate(id, fullName, email, phone, password);
    }
}