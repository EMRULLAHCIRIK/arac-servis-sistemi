package com.aracservis.model;

public abstract class BaseUser extends BaseEntity {
    protected String fullName;
    protected String email;
    protected String phone;
    protected String password;
    protected String role;

    public BaseUser(int id, String fullName, String email, String phone, String password, String role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
    }

    public abstract String getDashboardTitle();
    public abstract boolean canManageWorkOrders();

    @Override
    public void validate() {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Ad soyad boş olamaz.");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Geçerli bir e-posta giriniz.");
        if (password == null || password.length() < 4) throw new IllegalArgumentException("Şifre en az 4 karakter olmalıdır.");
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
}