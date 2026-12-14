import java.util.List;
import java.util.Scanner;

public class InteractiveMain {
    public static void main(String[] args) {
        WarnetManager warnet = WarnetManager.getInstance();
        isiDataAwal(warnet);

        Scanner input = new Scanner(System.in);
        String pilih = "";

        while (!pilih.equals("0")) {
            System.out.println("\n== Warnet Siberian Tiger ==");
            System.out.println("1. Cek PC");
            System.out.println("2. Member & Saldo");
            System.out.println("3. Pemesanan");
            System.out.println("4. Pindah PC");
            System.out.println("5. Maintenance PC");
            System.out.println("6. Selesai Sesi");
            System.out.println("7. Sesi Aktif & Pendapatan");
            System.out.println("0. Keluar");
            System.out.print("Pilih: ");
            pilih = input.nextLine().trim();

            try {
                if (pilih.equals("1")) {
                    tampilPC(warnet);
                } else if (pilih.equals("2")) {
                    menuMember(input, warnet);
                } else if (pilih.equals("3")) {
                    menuCheckIn(input, warnet);
                } else if (pilih.equals("4")) {
                    menuPindahPC(input, warnet);
                } else if (pilih.equals("5")) {
                    menuMaintenance(input, warnet);
                } else if (pilih.equals("6")) {
                    menuCheckOut(input, warnet);
                } else if (pilih.equals("7")) {
                    System.out.println("\nSesi aktif:");
                    List<BillingSession> aktif = warnet.getActiveSessions();
                    if (aktif.isEmpty()) {
                        System.out.println("- belum ada sesi aktif");
                    } else {
                        for (BillingSession s : aktif) {
                            System.out.println("  " + s);
                        }
                    }
                    System.out.println("Total pemasukan: Rp" + (long) warnet.getTotalRevenue());
                } else if (pilih.equals("0")) {
                    System.out.println("Program ditutup.");
                } else {
                    System.out.println("Menu tidak ada, pilih 0-7.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka.");
            } catch (Exception e) {
                System.out.println("Gagal: " + e.getMessage());
            }
        }

        input.close();
    }

    private static void isiDataAwal(WarnetManager warnet) {
        warnet.addStation(new RegularPC("1", 6000, "RTX 3060"));
        warnet.addStation(new RegularPC("2", 6000, "RTX 3060"));
        warnet.addStation(new VipGamingPC("3", 10000, 3000, "240Hz IPS"));
        warnet.addStation(new VipGamingPC("4", 10000, 3000, "240Hz IPS"));

        warnet.addMember(new Member("1", "Raihan", 50000));
        warnet.addMember(new Member("2", "Sinta", 30000));
    }

    private static void tampilPC(WarnetManager warnet) {
        System.out.println("\nDaftar PC:");
        for (ComputerStation pc : warnet.getAllStations()) {
            System.out.println("  " + pc);
        }
    }

    private static void menuMember(Scanner input, WarnetManager warnet) {
        System.out.println("\nDaftar Member:");
        for (Member m : warnet.getAllMembers()) {
            System.out.println("  " + m);
        }

        System.out.println("1. Tambah member  2. Top-up saldo  0. Kembali");
        System.out.print("Pilih: ");
        String aksi = input.nextLine().trim();

        if (aksi.equals("1")) {
            System.out.print("ID Member: ");
            String id = input.nextLine().trim();
            System.out.print("Nama: ");
            String nama = input.nextLine().trim();
            System.out.print("Saldo awal: ");
            double saldo = Double.parseDouble(input.nextLine().trim());

            Member baru = new Member(id, nama, saldo);
            warnet.addMember(baru);
            System.out.println("Member baru tersimpan: " + baru);
        } else if (aksi.equals("2")) {
            System.out.print("ID Member: ");
            String id = input.nextLine().trim();
            System.out.print("Nominal top-up: ");
            double nominal = Double.parseDouble(input.nextLine().trim());

            Member m = warnet.findMember(id);
            m.topUp(nominal);
            System.out.println("Top-up sukses. Saldo " + m.getName() + ": Rp" + (long) m.getBalance());
        }
    }

    private static void menuCheckIn(Scanner input, WarnetManager warnet) {
        tampilPC(warnet);
        System.out.print("ID Member: ");
        String idMember = input.nextLine().trim();
        System.out.print("No. PC: ");
        String kodePC = input.nextLine().trim();

        System.out.println("Paket tarif:");
        System.out.println("1. Per jam");
        System.out.println("2. Paket malam (Rp25000)");
        System.out.println("3. Diskon member 20%");
        System.out.print("Pilih paket: ");
        String paket = input.nextLine().trim();

        BillingStrategy strategy;
        if (paket.equals("1")) {
            strategy = new HourlyBillingStrategy();
        } else if (paket.equals("2")) {
            strategy = new NightPackageStrategy(25000);
        } else if (paket.equals("3")) {
            strategy = new MemberDiscountStrategy(20);
        } else {
            System.out.println("Paket tidak dikenal.");
            return;
        }

        BillingSession sesi = warnet.startSession(idMember, kodePC, strategy);
        System.out.println("Sesi #" + sesi.getSessionId() + " dimulai di PC " + sesi.getStation().getStationCode() + ".");
    }

    private static void menuPindahPC(Scanner input, WarnetManager warnet) {
        List<BillingSession> aktif = warnet.getActiveSessions();
        if (aktif.isEmpty()) {
            System.out.println("Belum ada sesi yang aktif.");
            return;
        }
        System.out.println("\nSesi aktif:");
        for (BillingSession s : aktif) {
            System.out.println("  " + s);
        }
        tampilPC(warnet);

        System.out.print("ID Sesi: ");
        String idSesi = input.nextLine().trim();
        System.out.print("Pindah ke PC: ");
        String pcBaru = input.nextLine().trim();

        warnet.switchSessionStation(idSesi, pcBaru);
        System.out.println("Sesi #" + idSesi + " dipindah ke PC " + pcBaru + ".");
    }

    private static void menuMaintenance(Scanner input, WarnetManager warnet) {
        tampilPC(warnet);
        System.out.println("1. Lapor rusak  2. Selesai servis");
        System.out.print("Pilih: ");
        String aksi = input.nextLine().trim();
        System.out.print("No. PC: ");
        String kode = input.nextLine().trim();

        if (aksi.equals("1")) {
            System.out.print("Keluhan: ");
            String keluhan = input.nextLine().trim();
            warnet.reportIssue(kode, keluhan);
            System.out.println("PC " + kode + " masuk maintenance.");
        } else if (aksi.equals("2")) {
            warnet.repairStation(kode);
            System.out.println("PC " + kode + " sudah siap dipakai lagi.");
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }

    private static void menuCheckOut(Scanner input, WarnetManager warnet) {
        List<BillingSession> aktif = warnet.getActiveSessions();
        if (aktif.isEmpty()) {
            System.out.println("Belum ada sesi aktif.");
            return;
        }
        System.out.println("\nSesi aktif:");
        for (BillingSession s : aktif) {
            System.out.println("  " + s);
        }

        System.out.print("ID Sesi: ");
        String idSesi = input.nextLine().trim();
        System.out.print("Durasi main (menit): ");
        int menit = Integer.parseInt(input.nextLine().trim());
        System.out.print("Bayar (BALANCE / CASH / QRIS): ");
        String metode = input.nextLine().trim();

        Invoice inv = warnet.checkoutSession(idSesi, menit, metode);
        System.out.println();
        inv.printReceipt();
    }
}
