package com.aracservis.ui;

import com.aracservis.dao.*;
import com.aracservis.model.*;
import com.aracservis.pattern.builder.WorkOrderBuilder;
import com.aracservis.pattern.strategy.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class StaffDashboard extends JFrame {
    private final BaseUser staff;
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final WorkOrderDAO workOrderDAO = new WorkOrderDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final UserDAO userDAO = new UserDAO();

    private DefaultTableModel apptModel, woModel, vehModel, custModel;
    private java.util.List<String[]> apptCache;

    public StaffDashboard(BaseUser staff) {
        this.staff = staff;
        setTitle(staff.getDashboardTitle());
        setSize(950, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topBar.add(new JLabel("Servis Personeli: " + staff.getFullName()), BorderLayout.WEST);
        JButton logoutBtn = new JButton("Çıkış Yap");
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        topBar.add(logoutBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Randevu Yönetimi", createAppointmentTab());
        tabs.addTab("İş Emri Takibi (State & Observer)", createWorkOrderTab());
        tabs.addTab("Müşteri & Araç Arama", createSearchTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll("");
    }

    private JPanel createAppointmentTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField filterF = new JTextField(14);
        JButton filterBtn = new JButton("Filtrele");
        JButton approveBtn = new JButton("Onayla");
        JButton cancelBtn = new JButton("İptal Et");
        JButton woBtn = new JButton("İş Emri Oluştur (Builder + Strategy)");

        bar.add(new JLabel("Plaka/Servis/Tarih:")); bar.add(filterF); bar.add(filterBtn);
        bar.add(approveBtn); bar.add(cancelBtn); bar.add(woBtn);

        apptModel = new DefaultTableModel(new String[]{"ID", "Plaka", "Servis Türü", "Tarih", "Açıklama", "Durum"}, 0);
        JTable table = new JTable(apptModel);

        filterBtn.addActionListener(e -> refreshAll(filterF.getText()));
        approveBtn.addActionListener(e -> updateApptStatus(table, "APPROVED"));
        cancelBtn.addActionListener(e -> updateApptStatus(table, "CANCELLED"));

        woBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Lütfen bir randevu seçin."); return; }
            String[] data = apptCache.get(row);
            String[] tariffs = {"Standart Tarife", "Acil Servis (+%25)", "Sadık Müşteri İndirimi (-%15)"};
            String choice = (String) JOptionPane.showInputDialog(this, "Fiyatlandırma Stratejisi Seçin:",
                    "Strategy Deseni", JOptionPane.QUESTION_MESSAGE, null, tariffs, tariffs[0]);
            if (choice == null) return;

            PricingStrategy strategy = switch (choice) {
                case "Acil Servis (+%25)" -> new UrgentPricing();
                case "Sadık Müşteri İndirimi (-%15)" -> new DiscountPricing();
                default -> new StandardPricing();
            };

            double basePrice = Double.parseDouble(data[7]);
            double finalPrice = strategy.calculatePrice(basePrice);
            try {
                WorkOrder wo = new WorkOrderBuilder()
                        .appointmentId(Integer.parseInt(data[0]))
                        .vehicleId(Integer.parseInt(data[6]))
                        .staffId(staff.getId())
                        .tasks(data[2] + " (" + strategy.getStrategyName() + ")")
                        .description(data[4])
                        .estimatedCost(finalPrice)
                        .build();
                workOrderDAO.createWorkOrder(wo);
                appointmentDAO.updateStatus(Integer.parseInt(data[0]), "APPROVED");
                refreshAll("");
                JOptionPane.showMessageDialog(this, "İş emri oluşturuldu! Hesaplanan Ücret: " + finalPrice + " TL");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        p.add(bar, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private void updateApptStatus(JTable table, String status) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        try {
            appointmentDAO.updateStatus(Integer.parseInt(apptModel.getValueAt(row, 0).toString()), status);
            refreshAll("");
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
    }

    private JPanel createWorkOrderTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton nextBtn = new JButton("Sonraki Duruma Geçir (State)");
        JButton cancelBtn = new JButton("İş Emrini İptal Et");
        JButton refBtn = new JButton("Yenile");
        bar.add(nextBtn); bar.add(cancelBtn); bar.add(refBtn);

        woModel = new DefaultTableModel(new String[]{"ID", "Plaka", "Personel", "İşlemler", "Ücret", "Durum", "Tarih"}, 0);
        JTable table = new JTable(woModel);

        nextBtn.addActionListener(e -> changeWorkOrderState(table, false));
        cancelBtn.addActionListener(e -> changeWorkOrderState(table, true));
        refBtn.addActionListener(e -> refreshAll(""));

        p.add(bar, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private void changeWorkOrderState(JTable table, boolean cancel) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Lütfen bir iş emri seçin."); return; }
        try {
            int id = Integer.parseInt(woModel.getValueAt(row, 0).toString());
            workOrderDAO.advanceState(id, cancel);
            refreshAll("");
            JOptionPane.showMessageDialog(this, "İş emri durumu güncellendi ve müşteriye bildirim gönderildi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Geçiş Hatası: " + ex.getMessage(), "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }

    private JPanel createSearchTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchF = new JTextField(16);
        JButton searchBtn = new JButton("Müşteri / Plaka Ara");
        bar.add(new JLabel("Arama:")); bar.add(searchF); bar.add(searchBtn);

        custModel = new DefaultTableModel(new String[]{"ID", "Müşteri Adı", "E-posta", "Telefon"}, 0);
        vehModel = new DefaultTableModel(new String[]{"ID", "Plaka", "Marka", "Model", "Yıl", "Km"}, 0);

        JPanel tables = new JPanel(new GridLayout(2, 1, 8, 8));
        tables.add(new JScrollPane(new JTable(custModel)));
        tables.add(new JScrollPane(new JTable(vehModel)));

        searchBtn.addActionListener(e -> {
            try {
                custModel.setRowCount(0);
                for (BaseUser u : userDAO.searchCustomers(searchF.getText())) {
                    custModel.addRow(new Object[]{u.getId(), u.getFullName(), u.getEmail(), u.getPhone()});
                }
                vehModel.setRowCount(0);
                for (Vehicle v : vehicleDAO.findAll(searchF.getText())) {
                    vehModel.addRow(new Object[]{v.getId(), v.getPlate(), v.getBrand(), v.getModel(), v.getModelYear(), v.getMileage()});
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        p.add(bar, BorderLayout.NORTH);
        p.add(tables, BorderLayout.CENTER);
        return p;
    }

    private void refreshAll(String filter) {
        try {
            apptModel.setRowCount(0);
            apptCache = appointmentDAO.findDetailed(0, filter);
            for (String[] r : apptCache) apptModel.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5]});

            woModel.setRowCount(0);
            for (String[] r : workOrderDAO.findDetailed(0)) woModel.addRow(r);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Yükleme hatası: " + ex.getMessage());
        }
    }
}