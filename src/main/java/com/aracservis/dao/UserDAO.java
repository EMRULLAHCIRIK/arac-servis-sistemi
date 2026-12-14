public void updateProfile(int userId, String fullName, String phone, String password) throws SQLException {
    if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Ad Soyad boş olamaz!");
    if (password == null || password.isBlank()) throw new IllegalArgumentException("Şifre boş olamaz!");
    String sql = "UPDATE users SET full_name = ?, phone = ?, password = ? WHERE id = ?";
    try (PreparedStatement ps = conn().prepareStatement(sql)) {
        ps.setString(1, fullName.trim());
        ps.setString(2, phone == null ? "" : phone.trim());
        ps.setString(3, password.trim());
        ps.setInt(4, userId);
        ps.executeUpdate();
    }
}

public void updateStaff(int userId, String fullName, String email, String phone, String password) throws SQLException {
    if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Ad Soyad boş olamaz!");
    if (email == null || email.isBlank()) throw new IllegalArgumentException("E-posta boş olamaz!");
    if (password == null || password.isBlank()) throw new IllegalArgumentException("Şifre boş olamaz!");
    String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, password = ? WHERE id = ? AND role = 'STAFF'";
    try (PreparedStatement ps = conn().prepareStatement(sql)) {
        ps.setString(1, fullName.trim());
        ps.setString(2, email.trim());
        ps.setString(3, phone == null ? "" : phone.trim());
        ps.setString(4, password.trim());
        ps.setInt(5, userId);
        ps.executeUpdate();
    }
}