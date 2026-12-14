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
