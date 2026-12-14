package com.aracservis.ui;

import com.aracservis.dao.*;
import com.aracservis.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminDashboard extends JFrame {
    private final UserDAO userDAO = new UserDAO();
    private final ServiceTypeDAO serviceTypeDAO = new ServiceTypeDAO();
    private final WorkOrderDAO workOrderDAO = new WorkOrderDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    private DefaultTableModel staffModel, serviceModel, woModel, apptModel;

    private DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public AdminDashboard(BaseUser admin) {
        setTitle(admin.getDashboardTitle());
        setSize(960, 560);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topBar.add(new JLabel("Yönetici: " + admin.getFullName()), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Çıkış Yap");
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        topBar.add(logoutBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Servis Personeli Yönetimi", createStaffTab());
        tabs.addTab("Servis Türleri", createServiceTypeTab());
        tabs.addTab("Tüm Randevular", createAppointmentsTab());
        tabs.addTab("Tüm İş Emirleri", createOverviewTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
    }

    private JPanel createStaffTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nameF = new JTextField(10), emailF = new JTextField(12), phoneF = new JTextField(9), passF = new JTextField("1234", 6);
        JButton addBtn = new JButton("Personel Ekle");
        JButton updBtn = new JButton("Seçili Personeli Güncelle");
        form.add(new JLabel("Ad:")); form.add(nameF);
        form.add(new JLabel("E-posta:")); form.add(emailF);
        form.add(new JLabel("Tel:")); form.add(phoneF);
        form.add(new JLabel("Şifre:")); form.add(passF);
        form.add(addBtn); form.add(updBtn);

        staffModel = readOnlyModel(new String[]{"ID", "Ad Soyad", "E-posta", "Telefon"});
        JTable staffTable = new JTable(staffModel);

        addBtn.addActionListener(e -> {
            try {
                userDAO.createUser(new ServiceStaff(0, nameF.getText().trim(), emailF.getText().trim(), phoneF.getText().trim(), passF.getText().trim()));
                nameF.setText(""); emailF.setText(""); phoneF.setText("");
                refreshAll();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        updBtn.addActionListener(e -> {
            int row = staffTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Lütfen güncellenecek personeli seçin."); return; }
            int staffId = Integer.parseInt(staffModel.getValueAt(row, 0).toString());
            JTextField uName = new JTextField(staffModel.getValueAt(row, 1).toString());
            JTextField uEmail = new JTextField(staffModel.getValueAt(row, 2).toString());
            JTextField uPhone = new JTextField(staffModel.getValueAt(row, 3).toString());
            JTextField uPass = new JTextField("1234");
            Object[] msg = {"Ad Soyad:", uName, "E-posta:", uEmail, "Telefon:", uPhone, "Yeni Şifre:", uPass};
            if (JOptionPane.showConfirmDialog(this, msg, "Personel Bilgisi Güncelle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    userDAO.updateStaff(staffId, uName.getText(), uEmail.getText(), uPhone.getText(), uPass.getText());
                    refreshAll();
                    JOptionPane.showMessageDialog(this, "Personel bilgileri güncellendi.");
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
            }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(staffTable), BorderLayout.CENTER);
        return p;
    }

    private JPanel createServiceTypeTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nameF = new JTextField(15), priceF = new JTextField("1500", 7);
        JButton addBtn = new JButton("Servis Türü Ekle"), delBtn = new JButton("Seçileni Sil");
        form.add(new JLabel("Servis Adı:")); form.add(nameF);
        form.add(new JLabel("Baz Fiyat (TL):")); form.add(priceF);
        form.add(addBtn); form.add(delBtn);

        serviceModel = readOnlyModel(new String[]{"ID", "Servis Türü", "Baz Fiyat (TL)"});
        JTable table = new JTable(serviceModel);

        addBtn.addActionListener(e -> {
            try {
                serviceTypeDAO.add(new ServiceType(0, nameF.getText().trim(), Double.parseDouble(priceF.getText().trim())));
                nameF.setText("");
                refreshAll();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) return;
            try {
                serviceTypeDAO.delete(Integer.parseInt(serviceModel.getValueAt(row, 0).toString()));
                refreshAll();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel createAppointmentsTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refBtn = new JButton("Randevuları Yenile");
        bar.add(refBtn);

        apptModel = readOnlyModel(new String[]{"ID", "Müşteri", "Plaka", "Servis Türü", "Tarih", "Açıklama", "Durum"});
        refBtn.addActionListener(e -> refreshAll());

        p.add(bar, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(apptModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createOverviewTab() {
        JPanel p = new JPanel(new BorderLayout());
        woModel = readOnlyModel(new String[]{"ID", "Plaka", "Personel", "İşlemler", "Ücret", "Durum", "Tarih"});
        p.add(new JScrollPane(new JTable(woModel)), BorderLayout.CENTER);
        return p;
    }

    private void refreshAll() {
        try {
            staffModel.setRowCount(0);
            for (BaseUser u : userDAO.findByRole("STAFF")) {
                staffModel.addRow(new Object[]{u.getId(), u.getFullName(), u.getEmail(), u.getPhone()});
            }
            serviceModel.setRowCount(0);
            for (ServiceType s : serviceTypeDAO.findAll()) {
                serviceModel.addRow(new Object[]{s.getId(), s.getName(), s.getBasePrice()});
            }
            apptModel.setRowCount(0);
            for (String[] r : appointmentDAO.findDetailed(0, "")) {
                apptModel.addRow(new Object[]{r[0], r[8], r[1], r[2], r[3], r[4], r[5]});
            }
            woModel.setRowCount(0);
            for (String[] r : workOrderDAO.findDetailed(0)) woModel.addRow(r);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
    }
}