package com.aracservis.ui;

import com.aracservis.dao.*;
import com.aracservis.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerDashboard extends JFrame {
    private final BaseUser user;
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final ServiceTypeDAO serviceTypeDAO = new ServiceTypeDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final WorkOrderDAO workOrderDAO = new WorkOrderDAO();
    private final UserDAO userDAO = new UserDAO();

    private DefaultTableModel vehicleModel, apptModel, woModel, notifModel, historyModel;
    private JComboBox<Vehicle> vehicleBox;

    private DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public CustomerDashboard(BaseUser user) {
        this.user = user;
        setTitle(user.getDashboardTitle());
        setSize(900, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topBar.add(new JLabel("Hoş geldiniz, " + user.getFullName() + " (Müşteri)"), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Çıkış Yap");
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        topBar.add(logoutBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Araçlarım", createVehiclePanel());
        tabs.addTab("Randevularım", createAppointmentPanel());
        tabs.addTab("İş Emirleri & Bildirimler", createTrackingPanel());
        tabs.addTab("Bakım Geçmişi & Profil", createHistoryAndProfilePanel());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
    }

    private JPanel createVehiclePanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField plateF = new JTextField(8), brandF = new JTextField(8), modelF = new JTextField(8);
        JTextField yearF = new JTextField("2022", 5), kmF = new JTextField("50000", 6);
        JButton addBtn = new JButton("Araç Ekle"), delBtn = new JButton("Seçili Aracı Sil");

        form.add(new JLabel("Plaka:")); form.add(plateF);
        form.add(new JLabel("Marka:")); form.add(brandF);
        form.add(new JLabel("Model:")); form.add(modelF);
        form.add(new JLabel("Yıl:")); form.add(yearF);
        form.add(new JLabel("Km:")); form.add(kmF);
        form.add(addBtn); form.add(delBtn);

        vehicleModel = readOnlyModel(new String[]{"ID", "Plaka", "Marka", "Model", "Yıl", "Kilometre"});
        JTable table = new JTable(vehicleModel);

        addBtn.addActionListener(e -> {
            try {
                Vehicle v = new Vehicle(0, user.getId(), plateF.getText().trim(), brandF.getText().trim(), modelF.getText().trim(),
                        Integer.parseInt(yearF.getText().trim()), Integer.parseInt(kmF.getText().trim()));
                vehicleDAO.addVehicle(v);
                plateF.setText(""); brandF.setText(""); modelF.setText("");
                refreshAll();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Hata: Yıl ve Kilometre sayısal olmalıdır.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            try {
                vehicleDAO.deleteVehicle(Integer.parseInt(vehicleModel.getValueAt(row, 0).toString()), user.getId());
                refreshAll();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel createAppointmentPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        vehicleBox = new JComboBox<>();
        JComboBox<ServiceType> serviceBox = new JComboBox<>();
        try { for (ServiceType s : serviceTypeDAO.findAll()) serviceBox.addItem(s); } catch (Exception ignored) {}

        JTextField dateF = new JTextField("2026-12-20 10:00", 13);
        JTextField descF = new JTextField(12);
        JButton createBtn = new JButton("Randevu Oluştur"), cancelBtn = new JButton("Randevuyu İptal Et");

        form.add(new JLabel("Araç:")); form.add(vehicleBox);
        form.add(new JLabel("Servis:")); form.add(serviceBox);
        form.add(new JLabel("Tarih:")); form.add(dateF);
        form.add(new JLabel("Not:")); form.add(descF);
        form.add(createBtn); form.add(cancelBtn);

        apptModel = readOnlyModel(new String[]{"ID", "Plaka", "Servis Türü", "Tarih", "Açıklama", "Durum"});
        JTable table = new JTable(apptModel);

        createBtn.addActionListener(e -> {
            try {
                Vehicle v = (Vehicle) vehicleBox.getSelectedItem();
                ServiceType s = (ServiceType) serviceBox.getSelectedItem();
                if (v == null || s == null) throw new IllegalArgumentException("Önce araç eklemelisiniz.");
                appointmentDAO.createAppointment(new Appointment(0, v.getId(), s.getId(), dateF.getText().trim(), descF.getText(), "PENDING"));
                descF.setText("");
                refreshAll();
                JOptionPane.showMessageDialog(this, "Randevu oluşturuldu.");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            try {
                appointmentDAO.updateStatus(Integer.parseInt(apptModel.getValueAt(row, 0).toString()), "CANCELLED");
                refreshAll();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel createTrackingPanel() {
        JPanel p = new JPanel(new GridLayout(2, 1, 8, 8));
        woModel = readOnlyModel(new String[]{"İş Emri #", "Plaka", "Personel", "İşlemler", "Tahmini Ücret", "Durum", "Tarih"});
        notifModel = readOnlyModel(new String[]{"Bildirim Mesajı (Observer)", "Tarih"});

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createTitledBorder("Aktif ve Geçmiş İş Emirleri"));
        top.add(new JScrollPane(new JTable(woModel)));

        JPanel bot = new JPanel(new BorderLayout());
        bot.setBorder(BorderFactory.createTitledBorder("Durum Değişikliği Bildirimleri"));
        bot.add(new JScrollPane(new JTable(notifModel)));

        p.add(top); p.add(bot);
        return p;
    }

    private JPanel createHistoryAndProfilePanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        historyModel = readOnlyModel(new String[]{"Plaka", "Yapılan İşlem", "Toplam Ücret", "Tamamlanma Tarihi"});
        JPanel histPanel = new JPanel(new BorderLayout());
        histPanel.setBorder(BorderFactory.createTitledBorder("Tamamlanan Bakım/Onarım Geçmişi"));
        histPanel.add(new JScrollPane(new JTable(historyModel)));

        JPanel prof = new JPanel(new FlowLayout(FlowLayout.LEFT));
        prof.setBorder(BorderFactory.createTitledBorder("Profil Bilgilerimi Güncelle"));
        JTextField nameF = new JTextField(user.getFullName(), 14);
        JTextField phoneF = new JTextField(user.getPhone(), 12);
        JTextField passF = new JTextField(user.getPassword(), 10);
        JButton saveBtn = new JButton("Güncelle");
        prof.add(new JLabel("Ad Soyad:")); prof.add(nameF);
        prof.add(new JLabel("Telefon:")); prof.add(phoneF);
        prof.add(new JLabel("Şifre:")); prof.add(passF);
        prof.add(saveBtn);

        saveBtn.addActionListener(e -> {
            try {
                String name = nameF.getText().trim();
                String phone = phoneF.getText().trim();
                String pass = passF.getText().trim();
                if (name.isEmpty()) throw new IllegalArgumentException("Ad Soyad boş olamaz!");
                if (pass.isEmpty()) throw new IllegalArgumentException("Şifre boş olamaz!");
                userDAO.updateProfile(user.getId(), name, phone, pass);
                JOptionPane.showMessageDialog(this, "Profil güncellendi.");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        p.add(prof, BorderLayout.NORTH);
        p.add(histPanel, BorderLayout.CENTER);
        return p;
    }

    private void refreshAll() {
        try {
            vehicleModel.setRowCount(0);
            vehicleBox.removeAllItems();
            List<Vehicle> vehicles = vehicleDAO.findByCustomer(user.getId());
            for (Vehicle v : vehicles) {
                vehicleModel.addRow(new Object[]{v.getId(), v.getPlate(), v.getBrand(), v.getModel(), v.getModelYear(), v.getMileage()});
                vehicleBox.addItem(v);
            }
            apptModel.setRowCount(0);
            for (String[] r : appointmentDAO.findDetailed(user.getId(), "")) {
                apptModel.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5]});
            }
            woModel.setRowCount(0);
            for (String[] r : workOrderDAO.findDetailed(user.getId())) woModel.addRow(r);
            notifModel.setRowCount(0);
            for (String[] r : workOrderDAO.getNotifications(user.getId())) notifModel.addRow(r);
            historyModel.setRowCount(0);
            for (String[] r : vehicleDAO.getServiceHistory(user.getId())) historyModel.addRow(r);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Veriler yüklenemedi: " + ex.getMessage());
        }
    }
}