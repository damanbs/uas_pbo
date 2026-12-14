# Laporan UAS Praktikum Pemrograman Berbasis Objek (PBO)
## Siberian Tiger - Gaming Warnet Manager

---

## 1. Deskripsi Sistem & Analisis Kebutuhan

**Siberian Tiger - Gaming Warnet Manager** adalah aplikasi berbasis Java untuk mengelola operasional penyewaan PC dan billing pada warnet gaming. Sistem ini menangani pendaftaran & saldo *member*, penyewaan PC bertingkat (*Regular PC* dan *VIP Gaming PC*), pelaporan serta perbaikan (*maintenance*) unit PC, dan perhitungan tarif fleksibel berbasis paket maupun tarif per jam.

### Aktor / Pengguna Sistem
* **Operator Warnet**: mengelola unit PC, pendaftaran & *top-up* saldo `Member`, memulai/*check-out* sesi bermain, serta mencatat kerusakan & perbaikan PC.
* **Member / Pelanggan (`Member`)**: menyewa unit PC, memiliki saldo (*deposit*), memilih strategi tarif, dan membayar tagihan saat *check-out*.

---

## 2. Alur Bisnis Utama (3 Proses Bisnis)

### Alur 1: Registrasi Member, Top-Up Saldo & Check-in PC
1. Pelanggan didaftarkan sebagai `Member` dan dapat melakukan *top-up* saldo (`topUp`).
2. Pelanggan memilih unit PC (`RegularPC` atau `VipGamingPC`) yang berstatus `"AVAILABLE"` serta strategi tarif (`HourlyBillingStrategy`, `NightPackageStrategy`, atau `MemberDiscountStrategy`).
3. Sistem membuat objek `BillingSession` (`active = true`) dan mengubah status PC menjadi `"IN_USE"`. Jika PC sedang `"IN_USE"` atau `"MAINTENANCE"`, sistem menolak *check-in*.

### Alur 2: Pemeliharaan PC (*Maintenance*) & Perpindahan PC
1. Jika PC mengalami kendala teknis, operator memanggil `reportIssue(issue)` (dari interface `Maintainable`), sehingga status PC menjadi `"MAINTENANCE"` beserta catatan `issueNote`.
2. Sesi yang sedang aktif dapat dipindahkan ke PC lain yang `"AVAILABLE"` melalui `switchStation(newStation)`.
3. Setelah selesai diperbaiki, operator memanggil `repair()` untuk mengembalikan status PC menjadi `"AVAILABLE"`.

### Alur 3: Check-out, Kalkulasi Tagihan & Pembayaran
1. Saat selesai bermain, sesi diakhiri (`finishSession`) dengan memasukkan durasi bermain (menit) dan metode bayar (`BALANCE`, `CASH`, atau `QRIS`).
2. Sistem menghitung biaya secara polimorfik melalui `station.calculateHourlyRate()` dan `strategy.calculateCost(...)`.
3. Sistem membuat objek `Invoice`, memotong saldo member (jika bayar via `BALANCE`), mencetak struk, dan mengembalikan status PC menjadi `"AVAILABLE"`.

---

## 3. Tabel Pemenuhan Syarat UAS

| No | Persyaratan | Batasan | Implementasi pada Sistem |
| :--- | :--- | :--- | :--- |
| 1 | **Domain aplikasi** | Bebas, berdasarkan kebutuhan nyata / simulasi bisnis | Manajemen & Billing Warnet (`Siberian Tiger - Gaming Warnet Manager`) |
| 2 | **Jumlah class** | Minimal 10 class | **12 Class** (10 Class Bisnis + `Main.java` + `InteractiveMain.java`) + **2 Interface** (total 14 file Java) |
| 3 | **Proses bisnis** | Minimal 3 alur bisnis utama | 3 Alur Utama: Registrasi & Check-in, Maintenance & Pindah PC, Check-out & Invoice |
| 4 | **Encapsulation** | Wajib diterapkan secara konsisten | Atribut `private`/`protected` dengan validasi pada method/setter (saldo tidak boleh negatif, saldo dicek saat bayar, PC tidak `"AVAILABLE"` ditolak saat *check-in*) |
| 5 | **Inheritance** | Minimal 1 hierarki inheritance | 1 Hierarki: `ComputerStation` → `RegularPC`, `VipGamingPC` |
| 6 | **Abstract Class** | Minimal 1 | `ComputerStation` |
| 7 | **Interface** | Minimal 2 | 2 Interface: `Maintainable` dan `BillingStrategy` |
| 8 | **Polymorphism** | Harus dibuktikan melalui dynamic dispatch | `List<ComputerStation>` memanggil `calculateHourlyRate()` & `getSpecs()` secara dinamis; `BillingSession` memanggil `strategy.calculateCost()` tanpa `if-else` |
| 9 | **Relationship** | Dependency, association, aggregation/composition | **Inheritance** (`<|--`), **Realization** (`<|..`), **Composition** (`BillingSession` *-- `Invoice`), **Aggregation** (`WarnetManager` o-- `ComputerStation`, `Member`, `BillingSession`), **Association** (`BillingSession` --> `Member`, `ComputerStation`), **Dependency** (`BillingSession` ..> `BillingStrategy`) |
| 10 | **Array / Collection** | Mengelola sekumpulan objek | `ArrayList` di `WarnetManager` untuk mengelola daftar PC, member, dan sesi |
| 11 | **Design Pattern** | Sesuaikan dengan kebutuhan | **Strategy Pattern** (`BillingStrategy`) untuk variasi tarif & **Singleton Pattern** (`WarnetManager`) untuk pengelolaan terpusat |
| 12 | **UML** | Class Diagram lengkap | Disertakan pada Bagian 4 di bawah |
| 13 | **Implementasi** | Program Java dapat dikompilasi dan dijalankan | Dikompilasi dengan `javac 21.0.12` dan dijalankan via `Main` (simulasi) atau `InteractiveMain` (CLI interaktif) |
| 14 | **Dokumentasi** | Deskripsi sistem, desain, implementasi, dan pengujian | Termasuk lengkap di dalam laporan ini |

---

## 4. UML Class Diagram

```mermaid
classDiagram
    direction TB

    class Maintainable {
        <<interface>>
        +reportIssue(String issue) void
        +repair() void
        +isOperational() boolean
    }

    class BillingStrategy {
        <<interface>>
        +calculateCost(int minutes, double hourlyRate) double
        +getStrategyName() String
    }

    class HourlyBillingStrategy {
        +calculateCost(int minutes, double hourlyRate) double
        +getStrategyName() String
    }

    class NightPackageStrategy {
        -double flatRate
        +NightPackageStrategy(double flatRate)
        +calculateCost(int minutes, double hourlyRate) double
        +getStrategyName() String
    }

    class MemberDiscountStrategy {
        -double discountPercent
        +MemberDiscountStrategy(double discountPercent)
        +calculateCost(int minutes, double hourlyRate) double
        +getStrategyName() String
    }

    class ComputerStation {
        <<abstract>>
        #String stationCode
        #double baseHourlyRate
        #String status
        #String issueNote
        +ComputerStation(String stationCode, double baseHourlyRate)
        +getStationCode() String
        +getStatus() String
        +setStatus(String status) void
        +getIssueNote() String
        +reportIssue(String issue) void
        +repair() void
        +isOperational() boolean
        +calculateHourlyRate()* double
        +getSpecs()* String
    }

    class RegularPC {
        -String gpuSpec
        +RegularPC(String stationCode, double baseHourlyRate, String gpuSpec)
        +calculateHourlyRate() double
        +getSpecs() String
    }

    class VipGamingPC {
        -double gearFee
        -String monitorSpec
        +VipGamingPC(String stationCode, double baseHourlyRate, double gearFee, String monitorSpec)
        +calculateHourlyRate() double
        +getSpecs() String
    }

    class Member {
        -String memberId
        -String name
        -double balance
        +Member(String memberId, String name, double initialBalance)
        +topUp(double amount) void
        +deductBalance(double amount) void
        +getMemberId() String
        +getName() String
        +getBalance() double
    }

    class BillingSession {
        -String sessionId
        -Member member
        -ComputerStation station
        -BillingStrategy strategy
        -boolean active
        -Invoice invoice
        +BillingSession(String sessionId, Member member, ComputerStation station, BillingStrategy strategy)
        +switchStation(ComputerStation newStation) void
        +finishSession(String invoiceId, int minutes, String paymentMethod) Invoice
        +getSessionId() String
        +getStation() ComputerStation
        +isActive() boolean
        +getInvoice() Invoice
        +toString() String
    }

    class Invoice {
        -String invoiceId
        -String sessionId
        -String memberName
        -String stationCode
        -String strategyName
        -int durationMinutes
        -double totalAmount
        -String paymentMethod
        +Invoice(String invoiceId, String sessionId, String memberName, String stationCode, String strategyName, int durationMinutes, double totalAmount, String paymentMethod)
        +getTotalAmount() double
        +printReceipt() void
    }

    class WarnetManager {
        -WarnetManager instance$
        -List~ComputerStation~ stations
        -List~Member~ members
        -List~BillingSession~ sessions
        -int sessionCounter
        -int invoiceCounter
        -WarnetManager()
        +getInstance()$ WarnetManager
        +addStation(ComputerStation station) void
        +addMember(Member member) void
        +findStation(String code) ComputerStation
        +findMember(String memberId) Member
        +startSession(String memberId, String stationCode, BillingStrategy strategy) BillingSession
        +switchSessionStation(String sessionId, String newStationCode) void
        +checkoutSession(String sessionId, int minutes, String paymentMethod) Invoice
        +reportIssue(String stationCode, String issue) void
        +repairStation(String stationCode) void
        +getAllStations() List~ComputerStation~
        +getAllMembers() List~Member~
        +getActiveSessions() List~BillingSession~
        +getTotalRevenue() double
    }

    class Main {
        +main(String[] args)$ void
    }

    class InteractiveMain {
        +main(String[] args)$ void
        -initData(WarnetManager warnet)$ void
        -printMenu()$ void
        -showStations(WarnetManager warnet)$ void
        -handleMemberMenu(Scanner scanner, WarnetManager warnet)$ void
        -handleStartSession(Scanner scanner, WarnetManager warnet)$ void
        -handleSwitchStation(Scanner scanner, WarnetManager warnet)$ void
        -handleMaintenance(Scanner scanner, WarnetManager warnet)$ void
        -handleCheckout(Scanner scanner, WarnetManager warnet)$ void
        -showActiveSessionsAndRevenue(WarnetManager warnet)$ void
    }

    ComputerStation <|-- RegularPC
    ComputerStation <|-- VipGamingPC
    Maintainable <|.. ComputerStation

    BillingStrategy <|.. HourlyBillingStrategy
    BillingStrategy <|.. NightPackageStrategy
    BillingStrategy <|.. MemberDiscountStrategy

    BillingSession --> Member : "dimulai oleh"
    BillingSession --> ComputerStation : "menggunakan"
    BillingSession ..> BillingStrategy : "menghitung tarif"
    BillingSession *-- Invoice : "composition"

    WarnetManager o-- ComputerStation : "aggregation"
    WarnetManager o-- Member : "aggregation"
    WarnetManager o-- BillingSession : "aggregation"

    Main ..> WarnetManager : "menjalankan"
    InteractiveMain ..> WarnetManager : "menjalankan"
```

### Penjelasan Relasi Antarclass & Alasan Logisnya

| Relasi | Pasangan Class | Jenis | Alasan Logis Pemilihan Relasi |
| :--- | :--- | :--- | :--- |
| `<\|--` | `ComputerStation` → `RegularPC`, `VipGamingPC` | **Inheritance** | Keduanya sama-sama merupakan unit PC warnet (*is-a*) dengan atribut dasar yang identik (`stationCode`, `baseHourlyRate`, `status`, `issueNote`). Pewarisan mencegah duplikasi kode sekaligus memungkinkan perhitungan tarif dan spesifikasi berbeda lewat *override*. |
| `<\|..` | `Maintainable` → `ComputerStation` | **Realization** | Pemeliharaan (*lapor rusak* & *perbaikan*) adalah kapabilitas/perilaku terpisah (*can-do*). Dengan interface, jika nanti ada perangkat lain (misal kursi/headset) yang juga perlu di-maintenance, cukup mengimplementasikan `Maintainable` tanpa mengubah hierarki class. |
| `<\|..` | `BillingStrategy` → `HourlyBillingStrategy`, `NightPackageStrategy`, `MemberDiscountStrategy` | **Realization** | Ketiganya adalah algoritma perhitungan biaya yang berbeda tetapi punya kontrak input/output yang sama (`calculateCost`). Interface membuat skema tarif dapat ditukar saat runtime (**Strategy Pattern**). |
| `-->` | `BillingSession` → `Member`, `ComputerStation` | **Association** | Satu sesi bermain terhubung langsung ke satu member dan satu PC yang sedang dipakai. Dipilih *Association* (bukan *Composition*) karena ketika sesi selesai, objek `Member` dan `ComputerStation` harus tetap ada untuk sesi berikutnya. |
| `o--` | `WarnetManager` → `ComputerStation`, `Member`, `BillingSession` | **Aggregation** | `WarnetManager` berperan sebagai wadah pengelola (*registry*) dalam `ArrayList`. Objek `RegularPC`, `VipGamingPC`, dan `Member` dibuat di luar (`Main`/`InteractiveMain`) lalu didaftarkan ke `WarnetManager`, sehingga siklus hidupnya tidak terikat mati pada `WarnetManager`. |
| `*--` | `BillingSession` → `Invoice` | **Composition** | `Invoice` hanya lahir di dalam method `finishSession()` milik `BillingSession` dan merepresentasikan tagihan dari sesi tersebut saja. Tanpa `BillingSession`, `Invoice` tidak memiliki makna atau keberadaan mandiri (*part-of* yang kuat). |
| `..>` | `BillingSession` → `BillingStrategy` | **Dependency** | `BillingSession` hanya bergantung pada abstraksi `BillingStrategy` untuk menghitung biaya saat *check-out* tanpa terikat pada rumus konkret mana pun. Jika ada promo baru, `BillingSession` tidak perlu diubah. |
| `..>` | `Main`, `InteractiveMain` → `WarnetManager` | **Dependency** | Keduanya adalah *entry point* antarmuka (simulasi/CLI) yang memanggil layanan `WarnetManager.getInstance()` untuk mengeksekusi proses bisnis tanpa menyimpan state bisnis sendiri. |

---

## 5. Pembuktian Dynamic Dispatch & Design Pattern

1. **Dynamic Dispatch pada `ComputerStation`**:
   Saat `Main` menampilkan semua unit PC dari `List<ComputerStation>`, method `calculateHourlyRate()` dan `getSpecs()` memanggil implementasi `RegularPC` atau `VipGamingPC` sesuai objek aslinya.
2. **Dynamic Dispatch & Strategy Pattern pada `BillingStrategy`**:
   Di `BillingSession.finishSession(...)`, perhitungan biaya berjalan secara polimorfik tanpa `if-else`:
   ```java
   double hourlyRate = station.calculateHourlyRate(); // Dynamic dispatch 1 (tipe PC)
   double totalCost = strategy.calculateCost(minutes, hourlyRate); // Dynamic dispatch 2 (strategi tarif)
   ```
3. **Singleton Pattern pada `WarnetManager`**:
   Menjamin seluruh data PC, member, dan sesi dikelola oleh satu instance tunggal (`WarnetManager.getInstance()`).

---

## 6. Struktur Folder & Source Code Lengkap (14 File Java)

Seluruh file disatukan dalam **1 package** (`com.siberiantiger.warnet`) agar ringkas dan mudah dikompilasi:

```text
src/com/siberiantiger/warnet/
├── Maintainable.java
├── BillingStrategy.java
├── HourlyBillingStrategy.java
├── NightPackageStrategy.java
├── MemberDiscountStrategy.java
├── ComputerStation.java
├── RegularPC.java
├── VipGamingPC.java
├── Member.java
├── Invoice.java
├── BillingSession.java
├── WarnetManager.java
├── Main.java
└── InteractiveMain.java
```

### 6.1 `Maintainable.java`
```java
package com.siberiantiger.warnet;

public interface Maintainable {
    void reportIssue(String issue);
    void repair();
    boolean isOperational();
}
```

### 6.2 `BillingStrategy.java`
```java
package com.siberiantiger.warnet;

public interface BillingStrategy {
    double calculateCost(int minutes, double hourlyRate);
    String getStrategyName();
}
```

### 6.3 `HourlyBillingStrategy.java`
```java
package com.siberiantiger.warnet;

public class HourlyBillingStrategy implements BillingStrategy {
    @Override
    public double calculateCost(int minutes, double hourlyRate) {
        return Math.round((minutes / 60.0) * hourlyRate);
    }

    @Override
    public String getStrategyName() {
        return "Tarif Reguler Per Jam";
    }
}
```

### 6.4 `NightPackageStrategy.java`
```java
package com.siberiantiger.warnet;

public class NightPackageStrategy implements BillingStrategy {
    private final double flatRate;

    public NightPackageStrategy(double flatRate) {
        this.flatRate = flatRate;
    }

    @Override
    public double calculateCost(int minutes, double hourlyRate) {
        return flatRate;
    }

    @Override
    public String getStrategyName() {
        return "Paket Malam Flat (Rp" + (long) flatRate + ")";
    }
}
```

### 6.5 `MemberDiscountStrategy.java`
```java
package com.siberiantiger.warnet;

public class MemberDiscountStrategy implements BillingStrategy {
    private final double discountPercent;

    public MemberDiscountStrategy(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateCost(int minutes, double hourlyRate) {
        double baseCost = (minutes / 60.0) * hourlyRate;
        return Math.round(baseCost * (1.0 - discountPercent / 100.0));
    }

    @Override
    public String getStrategyName() {
        return "Diskon Member (" + (int) discountPercent + "%)";
    }
}
```

### 6.6 `ComputerStation.java`
```java
package com.siberiantiger.warnet;

public abstract class ComputerStation implements Maintainable {
    protected String stationCode;
    protected double baseHourlyRate;
    protected String status; // AVAILABLE, IN_USE, MAINTENANCE
    protected String issueNote;

    public ComputerStation(String stationCode, double baseHourlyRate) {
        this.stationCode = stationCode;
        this.baseHourlyRate = baseHourlyRate;
        this.status = "AVAILABLE";
        this.issueNote = "";
    }

    public String getStationCode() {
        return stationCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (!status.equals("AVAILABLE") && !status.equals("IN_USE") && !status.equals("MAINTENANCE")) {
            throw new IllegalArgumentException("Status PC tidak valid: " + status);
        }
        this.status = status;
    }

    public String getIssueNote() {
        return issueNote;
    }

    @Override
    public void reportIssue(String issue) {
        this.issueNote = issue;
        this.status = "MAINTENANCE";
    }

    @Override
    public void repair() {
        this.issueNote = "";
        this.status = "AVAILABLE";
    }

    @Override
    public boolean isOperational() {
        return !status.equals("MAINTENANCE");
    }

    public abstract double calculateHourlyRate();

    public abstract String getSpecs();

    @Override
    public String toString() {
        return "[" + stationCode + "] " + getSpecs()
                + " | Rp" + (long) calculateHourlyRate() + "/jam"
                + " | Status: " + status
                + (issueNote.isEmpty() ? "" : " (Kendala: " + issueNote + ")");
    }
}
```

### 6.7 `RegularPC.java`
```java
package com.siberiantiger.warnet;

public class RegularPC extends ComputerStation {
    private final String gpuSpec;

    public RegularPC(String stationCode, double baseHourlyRate, String gpuSpec) {
        super(stationCode, baseHourlyRate);
        this.gpuSpec = gpuSpec;
    }

    @Override
    public double calculateHourlyRate() {
        return baseHourlyRate;
    }

    @Override
    public String getSpecs() {
        return "Regular PC (" + gpuSpec + ")";
    }
}
```

### 6.8 `VipGamingPC.java`
```java
package com.siberiantiger.warnet;

public class VipGamingPC extends ComputerStation {
    private final double gearFee;
    private final String monitorSpec;

    public VipGamingPC(String stationCode, double baseHourlyRate, double gearFee, String monitorSpec) {
        super(stationCode, baseHourlyRate);
        this.gearFee = gearFee;
        this.monitorSpec = monitorSpec;
    }

    @Override
    public double calculateHourlyRate() {
        return baseHourlyRate + gearFee;
    }

    @Override
    public String getSpecs() {
        return "VIP Gaming PC (" + monitorSpec + ", +Rp" + (long) gearFee + " gear)";
    }
}
```

### 6.9 `Member.java`
```java
package com.siberiantiger.warnet;

public class Member {
    private final String memberId;
    private final String name;
    private double balance;

    public Member(String memberId, String name, double initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Saldo awal tidak boleh negatif.");
        }
        this.memberId = memberId;
        this.name = name;
        this.balance = initialBalance;
    }

    public void topUp(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Nominal top-up harus lebih dari 0.");
        }
        this.balance += amount;
    }

    public void deductBalance(double amount) {
        if (this.balance < amount) {
            throw new IllegalStateException("Saldo " + name + " tidak cukup!");
        }
        this.balance -= amount;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public double getBalance() {
        return balance;
    }

    @Override
    public String toString() {
        return "[" + memberId + "] " + name + " | Saldo: Rp" + (long) balance;
    }
}
```

### 6.10 `Invoice.java`
```java
package com.siberiantiger.warnet;

public class Invoice {
    private final String invoiceId;
    private final String sessionId;
    private final String memberName;
    private final String stationCode;
    private final String strategyName;
    private final int durationMinutes;
    private final double totalAmount;
    private final String paymentMethod;

    public Invoice(String invoiceId, String sessionId, String memberName,
                   String stationCode, String strategyName, int durationMinutes,
                   double totalAmount, String paymentMethod) {
        this.invoiceId = invoiceId;
        this.sessionId = sessionId;
        this.memberName = memberName;
        this.stationCode = stationCode;
        this.strategyName = strategyName;
        this.durationMinutes = durationMinutes;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void printReceipt() {
        System.out.println("==========================================");
        System.out.println("  SIBERIAN TIGER - GAMING WARNET MANAGER");
        System.out.println("==========================================");
        System.out.println("Invoice ID  : " + invoiceId);
        System.out.println("Session ID  : " + sessionId);
        System.out.println("Member      : " + memberName);
        System.out.println("Unit PC     : " + stationCode);
        System.out.println("Paket Tarif : " + strategyName);
        System.out.println("Durasi Main : " + durationMinutes + " menit");
        System.out.println("Metode Bayar: " + paymentMethod);
        System.out.println("------------------------------------------");
        System.out.println("TOTAL BAYAR : Rp" + (long) totalAmount);
        System.out.println("==========================================");
    }
}
```

### 6.11 `BillingSession.java`
```java
package com.siberiantiger.warnet;

public class BillingSession {
    private final String sessionId;
    private final Member member;
    private ComputerStation station;
    private final BillingStrategy strategy;
    private boolean active;
    private Invoice invoice;

    public BillingSession(String sessionId, Member member, ComputerStation station, BillingStrategy strategy) {
        if (!station.getStatus().equals("AVAILABLE")) {
            throw new IllegalStateException("PC " + station.getStationCode() + " tidak tersedia!");
        }
        this.sessionId = sessionId;
        this.member = member;
        this.station = station;
        this.strategy = strategy;
        this.active = true;
        this.station.setStatus("IN_USE");
    }

    public void switchStation(ComputerStation newStation) {
        if (!newStation.getStatus().equals("AVAILABLE")) {
            throw new IllegalStateException("PC tujuan " + newStation.getStationCode() + " tidak tersedia!");
        }
        if (this.station.getStatus().equals("IN_USE")) {
            this.station.setStatus("AVAILABLE");
        }
        newStation.setStatus("IN_USE");
        this.station = newStation;
    }

    public Invoice finishSession(String invoiceId, int minutes, String paymentMethod) {
        if (!active) {
            throw new IllegalStateException("Sesi sudah berakhir.");
        }
        if (minutes <= 0) {
            throw new IllegalArgumentException("Durasi bermain harus lebih dari 0 menit.");
        }
        String method = paymentMethod.trim().toUpperCase();
        if (!method.equals("BALANCE") && !method.equals("CASH") && !method.equals("QRIS")) {
            throw new IllegalArgumentException("Metode bayar harus BALANCE, CASH, atau QRIS.");
        }
        // Dynamic Dispatch 1 (tipe PC) & Dynamic Dispatch 2 (strategi tarif)
        double hourlyRate = station.calculateHourlyRate();
        double totalCost = strategy.calculateCost(minutes, hourlyRate);

        if (method.equals("BALANCE")) {
            member.deductBalance(totalCost);
        }

        this.active = false;
        if (this.station.getStatus().equals("IN_USE")) {
            this.station.setStatus("AVAILABLE");
        }

        this.invoice = new Invoice(
                invoiceId, sessionId, member.getName(),
                station.getStationCode(), strategy.getStrategyName(),
                minutes, totalCost, method);
        return this.invoice;
    }

    public String getSessionId() {
        return sessionId;
    }

    public ComputerStation getStation() {
        return station;
    }

    public boolean isActive() {
        return active;
    }

    public Invoice getInvoice() {
        return invoice;
    }

    @Override
    public String toString() {
        return "[" + sessionId + "] Member: " + member.getName()
                + " | PC: " + station.getStationCode()
                + " | Paket: " + strategy.getStrategyName()
                + " | Status: " + (active ? "ACTIVE" : "COMPLETED");
    }
}
```

### 6.12 `WarnetManager.java`
```java
package com.siberiantiger.warnet;

import java.util.ArrayList;
import java.util.List;

public class WarnetManager {
    private static WarnetManager instance;

    private final List<ComputerStation> stations = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<BillingSession> sessions = new ArrayList<>();
    private int sessionCounter = 1;
    private int invoiceCounter = 1;

    private WarnetManager() {}

    public static WarnetManager getInstance() {
        if (instance == null) {
            instance = new WarnetManager();
        }
        return instance;
    }

    public void addStation(ComputerStation station) {
        for (ComputerStation s : stations) {
            if (s.getStationCode().equalsIgnoreCase(station.getStationCode())) {
                throw new IllegalArgumentException("Kode PC " + station.getStationCode() + " sudah terdaftar.");
            }
        }
        stations.add(station);
    }

    public void addMember(Member member) {
        for (Member m : members) {
            if (m.getMemberId().equalsIgnoreCase(member.getMemberId())) {
                throw new IllegalArgumentException("ID Member " + member.getMemberId() + " sudah terdaftar.");
            }
        }
        members.add(member);
    }

    public ComputerStation findStation(String code) {
        for (ComputerStation s : stations) {
            if (s.getStationCode().equalsIgnoreCase(code)) {
                return s;
            }
        }
        throw new IllegalArgumentException("PC " + code + " tidak ditemukan.");
    }

    public Member findMember(String memberId) {
        for (Member m : members) {
            if (m.getMemberId().equalsIgnoreCase(memberId)) {
                return m;
            }
        }
        throw new IllegalArgumentException("Member " + memberId + " tidak ditemukan.");
    }

    public BillingSession startSession(String memberId, String stationCode, BillingStrategy strategy) {
        Member member = findMember(memberId);
        ComputerStation station = findStation(stationCode);
        String id = String.valueOf(sessionCounter++);
        BillingSession session = new BillingSession(id, member, station, strategy);
        sessions.add(session);
        return session;
    }

    public void switchSessionStation(String sessionId, String newStationCode) {
        BillingSession session = findSession(sessionId);
        ComputerStation newStation = findStation(newStationCode);
        session.switchStation(newStation);
    }

    public Invoice checkoutSession(String sessionId, int minutes, String paymentMethod) {
        BillingSession session = findSession(sessionId);
        String invId = String.valueOf(invoiceCounter++);
        return session.finishSession(invId, minutes, paymentMethod);
    }

    public void reportIssue(String stationCode, String issue) {
        findStation(stationCode).reportIssue(issue);
    }

    public void repairStation(String stationCode) {
        findStation(stationCode).repair();
    }

    public List<ComputerStation> getAllStations() {
        return stations;
    }

    public List<Member> getAllMembers() {
        return members;
    }

    public List<BillingSession> getActiveSessions() {
        List<BillingSession> activeList = new ArrayList<>();
        for (BillingSession s : sessions) {
            if (s.isActive()) {
                activeList.add(s);
            }
        }
        return activeList;
    }

    public double getTotalRevenue() {
        double total = 0;
        for (BillingSession s : sessions) {
            if (!s.isActive() && s.getInvoice() != null) {
                total += s.getInvoice().getTotalAmount();
            }
        }
        return total;
    }

    private BillingSession findSession(String sessionId) {
        for (BillingSession s : sessions) {
            if (s.getSessionId().equalsIgnoreCase(sessionId)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Sesi " + sessionId + " tidak ditemukan.");
    }
}
```

### 6.13 `Main.java`
```java
package com.siberiantiger.warnet;

public class Main {
    public static void main(String[] args) {
        WarnetManager warnet = WarnetManager.getInstance();

        // Inisialisasi data PC (Polimorfisme: RegularPC & VipGamingPC disimpan sebagai ComputerStation)
        warnet.addStation(new RegularPC("1", 6000, "RTX 3060"));
        warnet.addStation(new RegularPC("2", 6000, "RTX 3060"));
        warnet.addStation(new VipGamingPC("3", 10000, 3000, "240Hz IPS"));

        // ALUR 1: Registrasi Member, Top-Up Saldo & Check-in PC
        System.out.println("=== ALUR 1: REGISTRASI MEMBER & CHECK-IN ===");
        Member raihan = new Member("1", "Raihan", 20000);
        raihan.topUp(30000); // Saldo menjadi Rp50.000
        warnet.addMember(raihan);

        Member sinta = new Member("2", "Sinta", 30000);
        warnet.addMember(sinta);

        BillingSession sesi1 = warnet.startSession("1", "3", new MemberDiscountStrategy(20));
        System.out.println("Sesi dimulai: " + sesi1.getSessionId() + " di PC " + sesi1.getStation().getStationCode());

        // Uji Validasi Enkapsulasi: coba pakai PC 3 yang sedang IN_USE
        try {
            warnet.startSession("2", "3", new HourlyBillingStrategy());
        } catch (IllegalStateException e) {
            System.out.println("[Validasi OK] Gagal check-in ganda: " + e.getMessage());
        }

        // ALUR 2: Maintenance PC & Pindah PC
        System.out.println("\n=== ALUR 2: MAINTENANCE & PINDAH PC ===");
        warnet.reportIssue("3", "Mouse double-click");
        warnet.switchSessionStation(sesi1.getSessionId(), "1");
        System.out.println("Sesi dipindah ke PC: " + sesi1.getStation().getStationCode());

        warnet.repairStation("3"); // Perbaiki PC 3 agar kembali AVAILABLE
        System.out.println("Status PC saat ini (Dynamic Dispatch):");
        for (ComputerStation pc : warnet.getAllStations()) {
            System.out.println(" - " + pc);
        }

        // ALUR 3: Check-out, Dynamic Dispatch & Pembayaran
        System.out.println("\n=== ALUR 3: CHECK-OUT & INVOICE ===");
        BillingSession sesi2 = warnet.startSession("2", "3", new MemberDiscountStrategy(20));
        Invoice inv2 = warnet.checkoutSession(sesi2.getSessionId(), 120, "BALANCE");
        inv2.printReceipt();
        System.out.println("Sisa saldo Sinta: Rp" + (long) sinta.getBalance());

        // Selesaikan sesi 1 dengan Paket Malam
        BillingSession sesi3 = warnet.startSession("1", "2", new NightPackageStrategy(25000));
        warnet.checkoutSession(sesi1.getSessionId(), 60, "CASH").printReceipt();
        warnet.checkoutSession(sesi3.getSessionId(), 300, "QRIS").printReceipt();

        System.out.println("\nTotal Pendapatan Warnet: Rp" + (long) warnet.getTotalRevenue());
    }
}
```

### 6.14 `InteractiveMain.java`
```java
package com.siberiantiger.warnet;

import java.util.List;
import java.util.Scanner;

public class InteractiveMain {
    public static void main(String[] args) {
        WarnetManager warnet = WarnetManager.getInstance();
        initData(warnet);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        showStations(warnet);
                        break;
                    case "2":
                        handleMemberMenu(scanner, warnet);
                        break;
                    case "3":
                        handleStartSession(scanner, warnet);
                        break;
                    case "4":
                        handleSwitchStation(scanner, warnet);
                        break;
                    case "5":
                        handleMaintenance(scanner, warnet);
                        break;
                    case "6":
                        handleCheckout(scanner, warnet);
                        break;
                    case "7":
                        showActiveSessionsAndRevenue(warnet);
                        break;
                    case "0":
                        running = false;
                        System.out.println("Terima kasih telah menggunakan Siberian Tiger - Gaming Warnet Manager.");
                        break;
                    default:
                        System.out.println("Menu tidak valid. Pilih angka 0-7.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Input harus berupa angka yang valid.");
            } catch (RuntimeException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static void initData(WarnetManager warnet) {
        warnet.addStation(new RegularPC("1", 6000, "RTX 3060"));
        warnet.addStation(new RegularPC("2", 6000, "RTX 3060"));
        warnet.addStation(new VipGamingPC("3", 10000, 3000, "240Hz IPS"));
        warnet.addStation(new VipGamingPC("4", 10000, 3000, "240Hz IPS"));

        warnet.addMember(new Member("1", "Raihan", 50000));
        warnet.addMember(new Member("2", "Sinta", 30000));
    }

    private static void printMenu() {
        System.out.println("\n=== SIBERIAN TIGER - GAMING WARNET MANAGER ===");
        System.out.println("1. Lihat Daftar & Status PC");
        System.out.println("2. Member & Top-Up Saldo");
        System.out.println("3. Check-in / Mulai Sesi PC");
        System.out.println("4. Pindah PC (Sesi Aktif)");
        System.out.println("5. Maintenance PC (Lapor Rusak / Perbaiki)");
        System.out.println("6. Check-out Sesi & Cetak Invoice");
        System.out.println("7. Lihat Sesi Aktif & Total Pendapatan");
        System.out.println("0. Keluar");
        System.out.print("Pilih menu: ");
    }

    private static void showStations(WarnetManager warnet) {
        System.out.println("\n--- Daftar Unit PC ---");
        for (ComputerStation pc : warnet.getAllStations()) {
            System.out.println(" - " + pc);
        }
    }

    private static void handleMemberMenu(Scanner scanner, WarnetManager warnet) {
        System.out.println("\n--- Daftar Member ---");
        for (Member m : warnet.getAllMembers()) {
            System.out.println(" - " + m);
        }

        System.out.print("Pilih aksi (1 = Tambah Member, 2 = Top-Up Saldo, Enter = Kembali): ");
        String action = scanner.nextLine().trim();
        if (action.isEmpty()) {
            return;
        }

        if (action.equals("1")) {
            System.out.print("ID Member (misal 3): ");
            String id = scanner.nextLine().trim();
            System.out.print("Nama Member: ");
            String name = scanner.nextLine().trim();
            System.out.print("Saldo Awal (Rp): ");
            double balance = Double.parseDouble(scanner.nextLine().trim());

            Member member = new Member(id, name, balance);
            warnet.addMember(member);
            System.out.println("Member berhasil ditambahkan: " + member);
        } else if (action.equals("2")) {
            System.out.print("ID Member: ");
            String id = scanner.nextLine().trim();
            System.out.print("Nominal Top-Up (Rp): ");
            double amount = Double.parseDouble(scanner.nextLine().trim());

            Member member = warnet.findMember(id);
            member.topUp(amount);
            System.out.println("Top-up berhasil! Saldo terbaru " + member.getName() + ": Rp" + (long) member.getBalance());
        } else {
            System.out.println("Aksi tidak valid.");
        }
    }

    private static void handleStartSession(Scanner scanner, WarnetManager warnet) {
        showStations(warnet);
        System.out.print("ID Member (misal 1): ");
        String memberId = scanner.nextLine().trim();
        System.out.print("Kode PC (misal 3): ");
        String stationCode = scanner.nextLine().trim();

        System.out.println("Pilih Strategi Tarif: 1 = Per Jam | 2 = Paket Malam (Rp25.000) | 3 = Diskon Member (20%)");
        System.out.print("Pilihan strategi: ");
        String stratChoice = scanner.nextLine().trim();

        BillingStrategy strategy;
        if (stratChoice.equals("2")) {
            strategy = new NightPackageStrategy(25000);
        } else if (stratChoice.equals("3")) {
            strategy = new MemberDiscountStrategy(20);
        } else if (stratChoice.equals("1")) {
            strategy = new HourlyBillingStrategy();
        } else {
            System.out.println("Pilihan strategi tidak valid.");
            return;
        }

        BillingSession session = warnet.startSession(memberId, stationCode, strategy);
        System.out.println("Check-in berhasil: " + session);
    }

    private static void handleSwitchStation(Scanner scanner, WarnetManager warnet) {
        List<BillingSession> active = warnet.getActiveSessions();
        if (active.isEmpty()) {
            System.out.println("Tidak ada sesi aktif.");
            return;
        }
        System.out.println("\n--- Sesi Aktif ---");
        for (BillingSession s : active) {
            System.out.println(" - " + s);
        }
        showStations(warnet);

        System.out.print("ID Sesi (misal 1): ");
        String sessionId = scanner.nextLine().trim();
        System.out.print("Kode PC Tujuan: ");
        String targetCode = scanner.nextLine().trim();

        warnet.switchSessionStation(sessionId, targetCode);
        System.out.println("Sesi " + sessionId + " berhasil dipindahkan ke " + targetCode.toUpperCase() + ".");
    }

    private static void handleMaintenance(Scanner scanner, WarnetManager warnet) {
        showStations(warnet);
        System.out.print("Pilih aksi (1 = Lapor Rusak, 2 = Selesai Perbaikan): ");
        String action = scanner.nextLine().trim();
        System.out.print("Kode PC: ");
        String code = scanner.nextLine().trim();

        if (action.equals("1")) {
            System.out.print("Deskripsi kendala: ");
            String issue = scanner.nextLine().trim();
            warnet.reportIssue(code, issue);
            System.out.println("PC " + code.toUpperCase() + " ditandai MAINTENANCE.");
        } else if (action.equals("2")) {
            warnet.repairStation(code);
            System.out.println("PC " + code.toUpperCase() + " selesai diperbaiki dan kembali AVAILABLE.");
        } else {
            System.out.println("Aksi tidak valid.");
        }
    }

    private static void handleCheckout(Scanner scanner, WarnetManager warnet) {
        List<BillingSession> active = warnet.getActiveSessions();
        if (active.isEmpty()) {
            System.out.println("Tidak ada sesi aktif untuk di-checkout.");
            return;
        }
        System.out.println("\n--- Sesi Aktif ---");
        for (BillingSession s : active) {
            System.out.println(" - " + s);
        }

        System.out.print("ID Sesi (misal 1): ");
        String sessionId = scanner.nextLine().trim();
        System.out.print("Durasi Bermain (menit): ");
        int minutes = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Metode Bayar (BALANCE / CASH / QRIS): ");
        String method = scanner.nextLine().trim();

        Invoice invoice = warnet.checkoutSession(sessionId, minutes, method);
        System.out.println();
        invoice.printReceipt();
    }

    private static void showActiveSessionsAndRevenue(WarnetManager warnet) {
        System.out.println("\n--- Sesi Aktif ---");
        List<BillingSession> active = warnet.getActiveSessions();
        if (active.isEmpty()) {
            System.out.println("(Tidak ada sesi aktif)");
        } else {
            for (BillingSession s : active) {
                System.out.println(" - " + s);
            }
        }
        System.out.println("Total Pendapatan Warnet: Rp" + (long) warnet.getTotalRevenue());
    }
}
```

---

## 7. Hasil Pengujian & Cara Menjalankan

### Output Program Saat Dijalankan (`Main.java`)
```text
=== ALUR 1: REGISTRASI MEMBER & CHECK-IN ===
Sesi dimulai: 1 di PC 3
[Validasi OK] Gagal check-in ganda: PC 3 tidak tersedia!

=== ALUR 2: MAINTENANCE & PINDAH PC ===
Sesi dipindah ke PC: 1
Status PC saat ini (Dynamic Dispatch):
 - [1] Regular PC (RTX 3060) | Rp6000/jam | Status: IN_USE
 - [2] Regular PC (RTX 3060) | Rp6000/jam | Status: AVAILABLE
 - [3] VIP Gaming PC (240Hz IPS, +Rp3000 gear) | Rp13000/jam | Status: AVAILABLE

=== ALUR 3: CHECK-OUT & INVOICE ===
==========================================
  SIBERIAN TIGER - GAMING WARNET MANAGER
==========================================
Invoice ID  : 1
Session ID  : 3
Member      : Sinta
Unit PC     : 3
Paket Tarif : Diskon Member (20%)
Durasi Main : 120 menit
Metode Bayar: BALANCE
------------------------------------------
TOTAL BAYAR : Rp20800
==========================================
Sisa saldo Sinta: Rp9200
==========================================
  SIBERIAN TIGER - GAMING WARNET MANAGER
==========================================
Invoice ID  : 2
Session ID  : 1
Member      : Raihan
Unit PC     : 1
Paket Tarif : Diskon Member (20%)
Durasi Main : 60 menit
Metode Bayar: CASH
------------------------------------------
TOTAL BAYAR : Rp4800
==========================================
==========================================
  SIBERIAN TIGER - GAMING WARNET MANAGER
==========================================
Invoice ID  : 3
Session ID  : 4
Member      : Raihan
Unit PC     : 2
Paket Tarif : Paket Malam Flat (Rp25000)
Durasi Main : 300 menit
Metode Bayar: QRIS
------------------------------------------
TOTAL BAYAR : Rp25000
==========================================

Total Pendapatan Warnet: Rp50600
```

### Perintah Kompilasi & Eksekusi
```powershell
# Kompilasi seluruh file dalam 1 perintah
& "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe" -encoding UTF-8 -d out src\com\siberiantiger\warnet\*.java

# Jalankan versi simulasi otomatis
& "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" -cp out com.siberiantiger.warnet.Main

# Jalankan versi CLI interaktif
& "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" -cp out com.siberiantiger.warnet.InteractiveMain
```
