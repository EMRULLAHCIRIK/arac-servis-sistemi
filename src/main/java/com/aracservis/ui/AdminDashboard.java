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

    private DefaultTableModel staffModel, serviceModel, woModel;

    public AdminDashboard(BaseUser admin) {
        setTitle(admin.getDashboardTitle());
        setSize(900, 540);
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
        tabs.addTab("Tüm İş Emirleri", createOverviewTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll();
    }

    private JPanel createStaffTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField nameF = new JTextField(10), emailF = new JTextField(12), phoneF = new JTextField(9), passF = new JTextField("1234", 6);
        JButton addBtn = new JButton("Personel Ekle");
        form.add(new JLabel("Ad:")); form.add(nameF);
        form.add(new JLabel("E-posta:")); form.add(emailF);
        form.add(new JLabel("Tel:")); form.add(phoneF);
        form.add(new JLabel("Şifre:")); form.add(passF);
        form.add(addBtn);

        staffModel = new DefaultTableModel(new String[]{"ID", "Ad Soyad", "E-posta", "Telefon"}, 0);
        addBtn.addActionListener(e -> {
            try {
                userDAO.createUser(new ServiceStaff(0, nameF.getText(), emailF.getText(), phoneF.getText(), passF.getText()));
                nameF.setText(""); emailF.setText(""); phoneF.setText("");
                refreshAll();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(staffModel)), BorderLayout.CENTER);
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

        serviceModel = new DefaultTableModel(new String[]{"ID", "Servis Türü", "Baz Fiyat (TL)"}, 0);
        JTable table = new JTable(serviceModel);

        addBtn.addActionListener(e -> {
            try {
                serviceTypeDAO.add(new ServiceType(0, nameF.getText(), Double.parseDouble(priceF.getText())));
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

    private JPanel createOverviewTab() {
        JPanel p = new JPanel(new BorderLayout());
        woModel = new DefaultTableModel(new String[]{"ID", "Plaka", "Personel", "İşlemler", "Ücret", "Durum", "Tarih"}, 0);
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
            woModel.setRowCount(0);
            for (String[] r : workOrderDAO.findDetailed(0)) woModel.addRow(r);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
    }
}