# PRJ-6: Araç Servis ve Bakım Yönetim Sistemi

**Kırklareli Üniversitesi – Mühendislik Fakültesi – Yazılım Mühendisliği Bölümü**  
**Ders:** Yazılım Mimarisi ve Tasarımı (Dönem Projesi)  
**Ekip:** EKİP.18

---

## 1. Proje Amacı ve Kapsamı
Bu proje; müşterilerin araçlarını sisteme kaydedip servis randevusu oluşturabildiği, servis personelinin randevu ve iş emri süreçlerini yönetebildiği, yöneticilerin ise personel ve servis türlerini tanımlayabildiği **Java tabanlı masaüstü** bir uygulamadır.

Uygulama; nesne yönelimli programlama (OOP) prensipleri, ilişkisel veritabanı (SQLite), 2 adet `Abstract Class` ve 6 farklı tasarım deseni (4 zorunlu + 2 ek) kullanılarak geliştirilmiştir.

---

## 2. Ekip Üyeleri
| Ad Soyad | GitHub Profili |
| :--- | :--- |
| Yaşar Emrullah Cırık | [https://github.com/EMRULLAHCIRIK](https://github.com/EMRULLAHCIRIK) |
| Ramazan İşleyen | [https://github.com/tekonolab](https://github.com/tekonolab) |
| Askat Kairatovich Adilbekov | [https://github.com/5230505095](https://github.com/5230505095) |

---

## 3. Kullanıcı Rolleri ve Yetkiler
* **Müşteri (`CUSTOMER`):** Kayıt/giriş yapma, profil güncelleme, araç ekleme/silme, servis randevusu oluşturma/iptal etme, iş emri durumunu, bildirimleri ve bakım geçmişini görüntüleme. *(Yalnızca kendi kayıtlarına erişebilir.)*
- **Servis Personeli (`STAFF`):** Müşteri ve araç ekleme/güncelleme, müşteri ve plaka arama, randevuları filtreleme/onaylama/iptal etme ve tarih güncelleme, randevudan iş emri oluşturma (Builder + Strategy), iş emri durumlarını ilerletme/iptal etme (State + Observer) ve tüm araçların bakım geçmişini görüntüleme.
- **Yönetici (`ADMIN`):** Servis personeli ekleme/listeleme/güncelleme, servis türleri ve baz fiyatları yönetme, sistemdeki tüm randevuları ve iş emirlerini izleme.
---

## 4. Kullanılan Teknolojiler ve Mimari
* **Dil:** Java 21+ (Maven)
* **Arayüz (GUI):** Java Swing + FlatLaf (Modern masaüstü teması)
* **Veritabanı:** SQLite (`sqlite-jdbc`) – Foreign Key destekli kalıcı ilişkisel veritabanı
* **Katmanlı Mimari:** `db` (Veritabanı), `model` (Varlıklar), `pattern` (Tasarım Desenleri), `dao` (Veri Erişim & İş Kuralları), `ui` (Kullanıcı Arayüzü)

---

## 5. Tasarım Desenleri ve Abstract Class Kullanımı

| Kategori | Yapı / Desen | Projedeki Sınıflar | Kullanım Amacı |
| :--- | :--- | :--- | :--- |
| **Abstract Class 1** | `BaseEntity` | `Vehicle`, `Appointment`, `WorkOrder`, `ServiceType`, `BaseUser` | Ortak `id`, `createdAt` alanlarını ve soyut `validate()` iş kuralı doğrulamasını tanımlar. |
| **Abstract Class 2** | `BaseUser` | `Customer`, `ServiceStaff`, `Admin` | Ortak kullanıcı alanlarını ve rol bazlı soyut `getDashboardTitle()` / `canManageWorkOrders()` davranışlarını tanımlar. |
| **Zorunlu Desen 1** | **Singleton** | `DatabaseManager` | SQLite bağlantısının ve tablo kurulumunun uygulama boyunca tek bir örnek üzerinden güvenli yönetilmesini sağlar. |
| **Zorunlu Desen 2** | **Factory Method** | `UserCreator`, `CustomerCreator`, `ServiceStaffCreator`, `AdminCreator`, `UserFactory` | Kullanıcı rollerine (`CUSTOMER`, `STAFF`, `ADMIN`) göre nesne üretimini soyut `UserCreator` sınıfının alt sınıflarına devreder; `createAndValidate()` metodu ile üretim sonrası doğrulamayı garanti eder. |
| **Zorunlu Desen 3** | **State** | `WorkOrderState` ve 6 somut durum (`PendingState`, `AcceptedState`, `InProgressState`, `CompletedState`, `DeliveredState`, `CancelledState`) | İş emrinin durum geçişlerini (`BEKLIYOR → ISLEME_ALINDI → DEVAM_EDIYOR → TAMAMLANDI → TESLIM_EDILDI / IPTAL_EDILDI`) `if-else` kullanmadan polimorfik olarak yönetir. |
| **Zorunlu Desen 4** | **Observer** | `WorkOrderObserver`, `NotificationObserver`, `HistoryObserver` | İş emri durumu değiştiğinde müşteriye otomatik bildirim kaydeder ve `TAMAMLANDI` durumunda araç servis geçmişini günceller. |
| **Ek Desen 1** | **Builder** | `WorkOrderBuilder` | Çok parametreli `WorkOrder` nesnesinin okunabilir, adım adım ve doğrulamalı (`validate()`) şekilde oluşturulmasını sağlar. |
| **Ek Desen 2** | **Strategy** | `PricingStrategy`, `StandardPricing`, `UrgentPricing`, `DiscountPricing` | Servis ücretinin seçilen tarifeye (Standart, Acil +%25, İndirimli -%15) göre çalışma zamanında dinamik hesaplanmasını sağlar. |

---

## 6. UML Diyagramları

### 6.1. Use-Case Diyagramı
```mermaid
flowchart LR
    C([Müşteri])
    S([Servis Personeli])
    A([Yönetici])

    subgraph Sistem [Araç Servis ve Bakım Yönetim Sistemi]
        UC1((Kayıt Ol / Giriş Yap))
        UC2((Araç Ekle / Listele / Sil))
        UC3((Randevu Oluştur / İptal Et))
        UC4((İş Emri, Bildirim ve Geçmiş Takibi))
        UC5((Randevu Onayla / İptal Et))
        UC6((İş Emri Oluştur & Fiyat Hesapla))
        UC7((İş Emri Durumunu İlerlet))
        UC8((Müşteri & Plaka Ara))
        UC9((Personel Yönetimi))
        UC10((Servis Türü Yönetimi))
    end

    C --- UC1
    C --- UC2
    C --- UC3
    C --- UC4
    S --- UC1
    S --- UC5
    S --- UC6
    S --- UC7
    S --- UC8
    A --- UC1
    A --- UC9
    A --- UC10
```

### 6.2. ER (Entity-Relationship) Diyagramı
```mermaid
erDiagram
    users ||--o{ vehicles : "sahip olur"
    users ||--o{ work_orders : "atanır (staff_id)"
    users ||--o{ notifications : "alır"
    vehicles ||--o{ appointments : "için alınır"
    service_types ||--o{ appointments : "türü"
    appointments ||--o| work_orders : "dönüşür"
    vehicles ||--o{ work_orders : "işlem görür"
    vehicles ||--o{ service_history : "geçmişi"
    work_orders ||--o| service_history : "kaydeder"

    users {
        int id PK
        string full_name
        string email UK
        string phone
        string password
        string role
    }
    vehicles {
        int id PK
        int customer_id FK
        string plate UK
        string brand
        string model
        int model_year
        int mileage
    }
    service_types {
        int id PK
        string name UK
        real base_price
    }
    appointments {
        int id PK
        int vehicle_id FK
        int service_type_id FK
        string appointment_date
        string description
        string status
    }
    work_orders {
        int id PK
        int appointment_id FK
        int vehicle_id FK
        int staff_id FK
        string tasks
        real estimated_cost
        string status
    }
    notifications {
        int id PK
        int user_id FK
        string message
        string created_at
    }
    service_history {
        int id PK
        int vehicle_id FK
        int work_order_id FK
        string summary
        real total_cost
    }
```

### 6.3. Class Diyagramı (Abstract Class ve Desen İlişkileri)
```mermaid
classDiagram
    class BaseEntity {
        <<abstract>>
        #int id
        #String createdAt
        +validate()* void
    }
    class BaseUser {
        <<abstract>>
        #String fullName
        #String email
        #String role
        +getDashboardTitle()* String
        +canManageWorkOrders()* boolean
    }
    class Customer {
        +getDashboardTitle() String
        +canManageWorkOrders() boolean
    }
    class ServiceStaff {
        +getDashboardTitle() String
        +canManageWorkOrders() boolean
    }
    class Admin {
        +getDashboardTitle() String
        +canManageWorkOrders() boolean
    }
    class UserCreator {
        <<abstract>>
        #instantiate()* BaseUser
        +createAndValidate() BaseUser
    }
    class CustomerCreator {
        #instantiate() BaseUser
    }
    class ServiceStaffCreator {
        #instantiate() BaseUser
    }
    class AdminCreator {
        #instantiate() BaseUser
    }
    class UserFactory {
        +getCreator(role)$ UserCreator
        +createUser(...)$ BaseUser
    }
    class Vehicle {
        -String plate
        -String brand
        -String model
        +validate() void
    }
    class WorkOrder {
        -WorkOrderState state
        -List~WorkOrderObserver~ observers
        +nextStatus() void
        +cancelOrder() void
        +setState(WorkOrderState) void
    }
    class WorkOrderState {
        <<interface>>
        +getStatusName() String
        +next(WorkOrder) void
        +cancel(WorkOrder) void
    }
    class WorkOrderObserver {
        <<interface>>
        +onStatusChanged(WorkOrder, String) void
    }
    class PricingStrategy {
        <<interface>>
        +calculatePrice(double) double
        +getStrategyName() String
    }

    BaseEntity <|-- BaseUser
    BaseEntity <|-- Vehicle
    BaseEntity <|-- WorkOrder
    BaseUser <|-- Customer
    BaseUser <|-- ServiceStaff
    BaseUser <|-- Admin
    UserCreator <|-- CustomerCreator
    UserCreator <|-- ServiceStaffCreator
    UserCreator <|-- AdminCreator
    UserFactory ..> UserCreator : uses
    CustomerCreator ..> Customer : creates
    ServiceStaffCreator ..> ServiceStaff : creates
    AdminCreator ..> Admin : creates
    WorkOrder o-- WorkOrderState
    WorkOrder o-- WorkOrderObserver
    WorkOrder ..> PricingStrategy : priced by
```

### 6.4. Sequence Diyagramı (İş Emri Durum İlerletme Akışı)
```mermaid
sequenceDiagram
    actor Personel as Servis Personeli
    participant UI as StaffDashboard
    participant DAO as WorkOrderDAO
    participant WO as WorkOrder
    participant ST as WorkOrderState
    participant OBS as Notification & History Observer
    participant DB as SQLite (DatabaseManager)

    Personel->>UI: "Sonraki Duruma Geçir" tıklar
    UI->>DAO: advanceState(workOrderId, false)
    DAO->>DB: SELECT * FROM work_orders
    DB-->>DAO: WorkOrder verisi (Builder ile üretilir)
    DAO->>WO: addObserver(NotificationObserver, HistoryObserver)
    DAO->>WO: nextStatus()
    WO->>ST: next(this)
    ST->>WO: setState(yeniDurum)
    WO->>OBS: onStatusChanged(this, yeniDurum)
    OBS->>DB: INSERT INTO notifications / service_history
    DAO->>DB: UPDATE work_orders SET status = yeniDurum
    DAO-->>UI: İşlem başarılı
    UI-->>Personel: Durum güncellendi mesajı
```

---

## 7. Kurulum ve Çalıştırma
1. Projeyi klonlayın:
   ```bash
   git clone https://github.com/EMRULLAHCIRIK/arac-servis-sistemi.git
   ```
2. Projeyi **IntelliJ IDEA** ile açın ve Maven bağımlılıklarının (`sqlite-jdbc`, `flatlaf`) inmesini bekleyin.
3. `src/main/java/com/aracservis/Main.java` dosyasını çalıştırın.
4. Uygulama ilk açılışta `arac_servis.db` veritabanını, tabloları ve aşağıdaki varsayılan hesapları otomatik oluşturur:
    - **Yönetici:** `admin@servis.com` / `1234`
    - **Servis Personeli:** `personel@servis.com` / `1234`
    - **Müşteri:** Giriş ekranındaki *"Müşteri Kaydı"* sekmesinden oluşturulabilir.
