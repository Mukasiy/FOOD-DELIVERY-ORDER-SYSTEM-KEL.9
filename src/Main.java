import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // ── inisialisasi data awal ──────────────────────────────────────────
        QueueSystem queueSystem = new QueueSystem();
        List<MenuItem> menuList = inisialisasiMenu();
        List<Member> memberList = new ArrayList<>();

        // ── shared menu objects ─────────────────────────────────────────────
        CustomerMenu customerMenu = new CustomerMenu(queueSystem, menuList, memberList, scanner);
        RestoranMenu restoranMenu = new RestoranMenu(queueSystem, menuList, memberList, scanner);

        // ── main loop ───────────────────────────────────────────────────────
        boolean running = true;
        while (running) {
            tampilkanHeader();
            System.out.println("Masuk sebagai:");
            System.out.println("1. Customer");
            System.out.println("2. Admin Restoran");
            System.out.println("0. Keluar");
            System.out.print("Pilih: ");

            int pilihan = inputAngka(scanner, 0, 2);
            switch (pilihan) {
                case 1 -> customerMenu.tampilkan();
                case 2 -> restoranMenu.tampilkan();
                case 0 -> {
                    System.out.println("\nTerima kasih! Sampai jumpa. 👋");
                    running = false;
                }
            }
        }

        scanner.close();
    }

    // ── banner ──────────────────────────────────────────────────────────────
    private static void tampilkanHeader() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║      🍜  DAPUR EXPRESS  🛵            ║");
        System.out.println("║     Sistem Pemesanan Makanan Online  ║");
        System.out.println("╚══════════════════════════════════════╝");
    }

    // ── seed data menu ──────────────────────────────────────────────────────
    private static List<MenuItem> inisialisasiMenu() {
        List<MenuItem> list = new ArrayList<>();
        list.add(new MenuItem("M01", "Nasi Goreng Spesial",  25000, 15));
        list.add(new MenuItem("M02", "Ayam Bakar Madu",      35000, 20));
        list.add(new MenuItem("M03", "Mie Goreng Jawa",      20000, 12));
        list.add(new MenuItem("M04", "Soto Ayam",            22000, 18));
        list.add(new MenuItem("M05", "Gado-Gado",            18000, 10));
        list.add(new MenuItem("M06", "Es Teh Manis",          5000,  3));
        list.add(new MenuItem("M07", "Jus Alpukat",          12000,  5));
        return list;
    }

    // ── input helper ────────────────────────────────────────────────────────
    private static int inputAngka(Scanner scanner, int min, int max) {
        while (true) {
            try {
                int angka = Integer.parseInt(scanner.nextLine().trim());
                if (angka >= min && angka <= max) return angka;
                System.out.print("Masukkan angka " + min + "-" + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("Input tidak valid, masukkan angka: ");
            }
        }
    }
}