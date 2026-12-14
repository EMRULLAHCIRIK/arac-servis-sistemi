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

    private DefaultTableModel apptModel, woModel, vehModel, custModel, historyModel;
    private java.util.List<String[]> apptCache;

    private DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public StaffDashboard(BaseUser staff) {
        this.staff = staff;
        setTitle(staff.getDashboardTitle());
        setSize(1020, 620);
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
        tabs.addTab("Müşteri & Araç Yönetimi", createSearchTab());
        tabs.addTab("Bakım Geçmişi", createHistoryTab());
        add(tabs, BorderLayout.CENTER);

        refreshAll("");
    }

    private JPanel createAppointmentTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField filterF = new JTextField(13);
        JButton filterBtn = new JButton("Filtrele");
        JButton approveBtn = new JButton("Onayla");
        JButton cancelBtn = new JButton("İptal Et");
        JButton dateBtn = new JButton("Tarih Güncelle");
        JButton woBtn = new JButton("İş Emri Oluştur (Builder + Strategy)");

        bar.add(new JLabel("Müşteri/Plaka/Servis/Tarih:")); bar.add(filterF); bar.add(filterBtn);
        bar.add(approveBtn); bar.add(cancelBtn); bar.add(dateBtn); bar.add(woBtn);

        apptModel = readOnlyModel(new String[]{"ID", "Müşteri", "Plaka", "Servis Türü", "Tarih", "Açıklama", "Durum"});
        JTable table = new JTable(apptModel);

        filterBtn.addActionListener(e -> refreshAll(filterF.getText()));
        approveBtn.addActionListener(e -> updateApptStatus(table, "APPROVED"));
        cancelBtn.addActionListener(e -> updateApptStatus(table, "CANCELLED"));

        dateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Lütfen bir randevu seçin."); return; }
            int apptId = Integer.parseInt(apptModel.getValueAt(row, 0).toString());
            String currentDate = apptModel.getValueAt(row, 4).toString();
            String newDate = JOptionPane.showInputDialog(this, "Yeni Tarih (yyyy-MM-dd HH:mm):", currentDate);
            if (newDate == null) return;
            try {
                appointmentDAO.updateAppointmentDate(apptId, newDate);
                refreshAll(filterF.getText());
                JOptionPane.showMessageDialog(this, "Randevu tarihi güncellendi.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });

        woBtn.addActionListener(e -> {
            if (!staff.canManageWorkOrders()) {
                JOptionPane.showMessageDialog(this, "İş emri oluşturma yetkiniz yok!");
                return;
            }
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
                refreshAll(filterF.getText());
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

        woModel = readOnlyModel(new String[]{"ID", "Plaka", "Personel", "İşlemler", "Ücret", "Durum", "Tarih"});
        JTable table = new JTable(woModel);

        nextBtn.addActionListener(e -> changeWorkOrderState(table, false));
        cancelBtn.addActionListener(e -> changeWorkOrderState(table, true));
        refBtn.addActionListener(e -> refreshAll(""));

        p.add(bar, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private void changeWorkOrderState(JTable table, boolean cancel) {
        if (!staff.canManageWorkOrders()) {
            JOptionPane.showMessageDialog(this, "İş emri durumunu değiştirme yetkiniz yok!");
            return;
        }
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
        JTextField searchF = new JTextField(14);
        JButton searchBtn = new JButton("Müşteri / Plaka Ara");
        JButton addCustBtn = new JButton("Müşteri Ekle");
        JButton addVehBtn = new JButton("Seçili Müşteriye Araç Ekle");
        JButton updVehBtn = new JButton("Seçili Aracı Güncelle");

        bar.add(new JLabel("Arama:")); bar.add(searchF); bar.add(searchBtn);
        bar.add(addCustBtn); bar.add(addVehBtn); bar.add(updVehBtn);

        custModel = readOnlyModel(new String[]{"ID", "Müşteri Adı", "E-posta", "Telefon"});
        vehModel = readOnlyModel(new String[]{"ID", "Müşteri ID", "Plaka", "Marka", "Model", "Yıl", "Km"});
        JTable custTable = new JTable(custModel);
        JTable vehTable = new JTable(vehModel);

        JPanel tables = new JPanel(new GridLayout(2, 1, 8, 8));
        JPanel cPanel = new JPanel(new BorderLayout());
        cPanel.setBorder(BorderFactory.createTitledBorder("Müşteriler"));
        cPanel.add(new JScrollPane(custTable));
        JPanel vPanel = new JPanel(new BorderLayout());
        vPanel.setBorder(BorderFactory.createTitledBorder("Araçlar"));
        vPanel.add(new JScrollPane(vehTable));
        tables.add(cPanel);
        tables.add(vPanel);

        Runnable loadSearch = () -> {
            try {
                custModel.setRowCount(0);
                for (BaseUser u : userDAO.searchCustomers(searchF.getText())) {
                    custModel.addRow(new Object[]{u.getId(), u.getFullName(), u.getEmail(), u.getPhone()});
                }
                vehModel.setRowCount(0);
                for (Vehicle v : vehicleDAO.findAll(searchF.getText())) {
                    vehModel.addRow(new Object[]{v.getId(), v.getCustomerId(), v.getPlate(), v.getBrand(), v.getModel(), v.getModelYear(), v.getMileage()});
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        };

        searchBtn.addActionListener(e -> loadSearch.run());

        addCustBtn.addActionListener(e -> {
            JTextField nameF = new JTextField(), emailF = new JTextField(), phoneF = new JTextField(), passF = new JTextField("1234");
            Object[] msg = {"Ad Soyad:", nameF, "E-posta:", emailF, "Telefon:", phoneF, "Şifre:", passF};
            if (JOptionPane.showConfirmDialog(this, msg, "Yeni Müşteri Ekle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    userDAO.createUser(new Customer(0, nameF.getText().trim(), emailF.getText().trim(), phoneF.getText().trim(), passF.getText().trim()));
                    loadSearch.run();
                    JOptionPane.showMessageDialog(this, "Müşteri eklendi.");
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
            }
        });

        addVehBtn.addActionListener(e -> {
            int row = custTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Önce yukarıdaki tablodan bir müşteri seçin."); return; }
            int customerId = Integer.parseInt(custModel.getValueAt(row, 0).toString());
            JTextField plateF = new JTextField(), brandF = new JTextField(), modelF = new JTextField(), yearF = new JTextField("2022"), kmF = new JTextField("0");
            Object[] msg = {"Plaka:", plateF, "Marka:", brandF, "Model:", modelF, "Yıl:", yearF, "Kilometre:", kmF};
            if (JOptionPane.showConfirmDialog(this, msg, "Müşteriye Araç Ekle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    Vehicle v = new Vehicle(0, customerId, plateF.getText().trim(), brandF.getText().trim(), modelF.getText().trim(),
                            Integer.parseInt(yearF.getText().trim()), Integer.parseInt(kmF.getText().trim()));
                    vehicleDAO.addVehicle(v);
                    loadSearch.run();
                    JOptionPane.showMessageDialog(this, "Araç eklendi.");
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
            }
        });

        updVehBtn.addActionListener(e -> {
            int row = vehTable.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Önce aşağıdaki tablodan bir araç seçin."); return; }
            int vehId = Integer.parseInt(vehModel.getValueAt(row, 0).toString());
            int custId = Integer.parseInt(vehModel.getValueAt(row, 1).toString());
            JTextField plateF = new JTextField(vehModel.getValueAt(row, 2).toString());
            JTextField brandF = new JTextField(vehModel.getValueAt(row, 3).toString());
            JTextField modelF = new JTextField(vehModel.getValueAt(row, 4).toString());
            JTextField yearF = new JTextField(vehModel.getValueAt(row, 5).toString());
            JTextField kmF = new JTextField(vehModel.getValueAt(row, 6).toString());
            Object[] msg = {"Plaka:", plateF, "Marka:", brandF, "Model:", modelF, "Yıl:", yearF, "Kilometre:", kmF};
            if (JOptionPane.showConfirmDialog(this, msg, "Araç Bilgisi Güncelle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try {
                    Vehicle v = new Vehicle(vehId, custId, plateF.getText().trim(), brandF.getText().trim(), modelF.getText().trim(),
                            Integer.parseInt(yearF.getText().trim()), Integer.parseInt(kmF.getText().trim()));
                    vehicleDAO.updateVehicle(v);
                    loadSearch.run();
                    JOptionPane.showMessageDialog(this, "Araç güncellendi.");
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
            }
        });

        p.add(bar, BorderLayout.NORTH);
        p.add(tables, BorderLayout.CENTER);
        return p;
    }

    private JPanel createHistoryTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refBtn = new JButton("Geçmişi Yenile");
        bar.add(refBtn);

        historyModel = readOnlyModel(new String[]{"Plaka", "Yapılan İşlem", "Toplam Ücret", "Tamamlanma Tarihi"});
        refBtn.addActionListener(e -> refreshAll(""));

        p.add(bar, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(historyModel)), BorderLayout.CENTER);
        return p;
    }

    private void refreshAll(String filter) {
        try {
            apptModel.setRowCount(0);
            apptCache = appointmentDAO.findDetailed(0, filter);
            for (String[] r : apptCache) {
                apptModel.addRow(new Object[]{r[0], r[8], r[1], r[2], r[3], r[4], r[5]});
            }
            woModel.setRowCount(0);
            for (String[] r : workOrderDAO.findDetailed(0)) woModel.addRow(r);

            historyModel.setRowCount(0);
            for (String[] r : vehicleDAO.getServiceHistory(0)) historyModel.addRow(r);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Yükleme hatası: " + ex.getMessage());
        }
    }
}