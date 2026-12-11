package com.aracservis.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static volatile DatabaseManager instance;
    private static final String DB_URL = "jdbc:sqlite:arac_servis.db";
    private Connection connection;

    private DatabaseManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON;");
            }
            initializeTables();
        } catch (SQLException e) {
            throw new RuntimeException("Veritabanı bağlantısı kurulamadı: " + e.getMessage(), e);
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initializeTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            // 1. Kullanıcılar (Müşteri, Personel, Yönetici)
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    phone TEXT,
                    password TEXT NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('CUSTOMER', 'STAFF', 'ADMIN')),
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP
                );
            """);

            // 2. Araçlar
            st.execute("""
                CREATE TABLE IF NOT EXISTS vehicles (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    customer_id INTEGER NOT NULL,
                    plate TEXT UNIQUE NOT NULL,
                    brand TEXT NOT NULL,
                    model TEXT NOT NULL,
                    model_year INTEGER NOT NULL,
                    mileage INTEGER NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE
                );
            """);

            // 3. Servis Türleri
            st.execute("""
                CREATE TABLE IF NOT EXISTS service_types (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT UNIQUE NOT NULL,
                    base_price REAL NOT NULL
                );
            """);

            // 4. Randevular
            st.execute("""
                CREATE TABLE IF NOT EXISTS appointments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    vehicle_id INTEGER NOT NULL,
                    service_type_id INTEGER NOT NULL,
                    appointment_date TEXT NOT NULL,
                    description TEXT,
                    status TEXT NOT NULL DEFAULT 'PENDING',
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
                    FOREIGN KEY (service_type_id) REFERENCES service_types(id)
                );
            """);

            // 5. İş Emirleri
            st.execute("""
                CREATE TABLE IF NOT EXISTS work_orders (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    appointment_id INTEGER,
                    vehicle_id INTEGER NOT NULL,
                    staff_id INTEGER,
                    tasks TEXT NOT NULL,
                    description TEXT,
                    estimated_cost REAL NOT NULL,
                    status TEXT NOT NULL DEFAULT 'BEKLIYOR',
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    completed_at TEXT,
                    FOREIGN KEY (appointment_id) REFERENCES appointments(id),
                    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
                    FOREIGN KEY (staff_id) REFERENCES users(id)
                );
            """);

            // 6. Bildirimler ve Servis Geçmişi (Observer Deseni için)
            st.execute("""
                CREATE TABLE IF NOT EXISTS notifications (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    message TEXT NOT NULL,
                    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS service_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    vehicle_id INTEGER NOT NULL,
                    work_order_id INTEGER NOT NULL,
                    summary TEXT NOT NULL,
                    total_cost REAL NOT NULL,
                    completed_at TEXT DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
                    FOREIGN KEY (work_order_id) REFERENCES work_orders(id)
                );
            """);

            // Varsayılan Yönetici, Personel ve Servis Türleri
            st.execute("""
                INSERT OR IGNORE INTO users (full_name, email, phone, password, role)
                VALUES ('Sistem Yöneticisi', 'admin@servis.com', '05000000000', '1234', 'ADMIN'),
                       ('Ahmet Usta', 'personel@servis.com', '05001112233', '1234', 'STAFF');
            """);
            st.execute("""
                INSERT OR IGNORE INTO service_types (name, base_price)
                VALUES ('Periyodik Bakım', 3500.0),
                       ('Yağ ve Filtre Değişimi', 1800.0),
                       ('Fren Kontrolü ve Balata', 2200.0),
                       ('Arıza Tespiti (Diagnostik)', 900.0);
            """);
        }
    }
}