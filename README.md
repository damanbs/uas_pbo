# Laporan UAS Praktikum Pemrograman Berbasis Objek (PBO)
## Siberian Tiger - Gaming Warnet Manager

Link Youtube : https://youtu.be/lorHSSZv5fg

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


### Perintah Kompilasi & Eksekusi
```powershell
# Kompilasi seluruh file dalam 1 perintah
& "C:\Program Files\Java\jdk-21.0.12\bin\javac.exe" -encoding UTF-8 -d out src\com\siberiantiger\warnet\*.java

# Jalankan versi simulasi otomatis
& "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" -cp out com.siberiantiger.warnet.Main

# Jalankan versi CLI interaktif
& "C:\Program Files\Java\jdk-21.0.12\bin\java.exe" -cp out com.siberiantiger.warnet.InteractiveMain
```
