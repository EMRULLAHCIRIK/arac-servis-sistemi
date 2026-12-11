package com.aracservis.ui;

import com.aracservis.dao.UserDAO;
import com.aracservis.model.BaseUser;
import com.aracservis.model.Customer;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("Araç Servis ve Bakım Yönetim Sistemi - Giriş");
        setSize(420, 320);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Giriş Yap", createLoginPanel());
        tabs.addTab("Müşteri Kaydı", createRegisterPanel());
        add(tabs);
    }

    private JPanel createLoginPanel() {
        JPanel p = new JPanel(new GridLayout(4, 2, 10, 12));
        p.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JTextField emailField = new JTextField("admin@servis.com");
        JPasswordField passField = new JPasswordField("1234");
        JButton loginBtn = new JButton("Giriş Yap");

        p.add(new JLabel("E-posta:")); p.add(emailField);
        p.add(new JLabel("Şifre:")); p.add(passField);
        p.add(new JLabel("")); p.add(loginBtn);
        p.add(new JLabel("<html><small>Admin: admin@servis.com / 1234</small></html>"));
        p.add(new JLabel("<html><small>Personel: personel@servis.com / 1234</small></html>"));

        loginBtn.addActionListener(e -> {
            try {
                BaseUser user = userDAO.login(emailField.getText().trim(), new String(passField.getPassword()));
                if (user == null) {
                    JOptionPane.showMessageDialog(this, "E-posta veya şifre hatalı!", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                dispose();
                switch (user.getRole()) {
                    case "CUSTOMER" -> new CustomerDashboard(user).setVisible(true);
                    case "STAFF" -> new StaffDashboard(user).setVisible(true);
                    case "ADMIN" -> new AdminDashboard(user).setVisible(true);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
        return p;
    }

    private JPanel createRegisterPanel() {
        JPanel p = new JPanel(new GridLayout(5, 2, 8, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JTextField nameF = new JTextField();
        JTextField emailF = new JTextField();
        JTextField phoneF = new JTextField();
        JPasswordField passF = new JPasswordField();
        JButton regBtn = new JButton("Kayıt Ol");

        p.add(new JLabel("Ad Soyad:")); p.add(nameF);
        p.add(new JLabel("E-posta:")); p.add(emailF);
        p.add(new JLabel("Telefon:")); p.add(phoneF);
        p.add(new JLabel("Şifre:")); p.add(passF);
        p.add(new JLabel("")); p.add(regBtn);

        regBtn.addActionListener(e -> {
            try {
                Customer c = new Customer(0, nameF.getText().trim(), emailF.getText().trim(),
                        phoneF.getText().trim(), new String(passF.getPassword()));
                userDAO.createUser(c);
                JOptionPane.showMessageDialog(this, "Kayıt başarılı! Giriş yapabilirsiniz.");
                nameF.setText(""); emailF.setText(""); phoneF.setText(""); passF.setText("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Kayıt hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });
        return p;
    }
}