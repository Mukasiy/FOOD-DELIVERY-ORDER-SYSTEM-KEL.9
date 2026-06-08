import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class RestoranMenu {
    private QueueSystem queueSystem;
    private List<MenuItem> menuList;
    private List<Member> memberList;
    private Scanner scanner;

    // counter sederhana untuk generate ID member baru
    private int memberCounter;

    public RestoranMenu(QueueSystem queueSystem, List<MenuItem> menuList,
                        List<Member> memberList, Scanner scanner) {
        this.queueSystem  = queueSystem;
        this.menuList     = menuList;
        this.memberList   = memberList;
        this.scanner      = scanner;
        this.memberCounter = memberList.size() + 1;
    }

    public void tampilkan() {
        boolean running = true;
        while (running) {
            System.out.println("\n========== MENU ADMIN RESTORAN ==========");
            System.out.println("--- Kelola Pesanan ---");
            System.out.println("1. Proses Pesanan Berikutnya");
            System.out.println("2. Lihat Antrian Aktif");
            System.out.println("3. Update Status Pesanan");
            System.out.println("--- Kelola Menu Makanan ---");
            System.out.println("4. Tambah Menu Baru");
            System.out.println("5. Edit Harga / Nama Menu");
            System.out.println("6. Lihat Semua Menu");
            System.out.println("--- Kelola Member ---");
            System.out.println("7. Tambah Member Baru");
            System.out.println("8. Lihat Semua Member");
            System.out.println("--- Laporan ---");
            System.out.println("9. Laporan Efisiensi");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            int pilihan = inputAngka(0, 9);
            switch (pilihan) {
                case 1 -> prosesPesanan();
                case 2 -> lihatAntrian();
                case 3 -> updateStatusPesanan();
                case 4 -> tambahMenu();
                case 5 -> editMenu();
                case 6 -> { tampilkanDaftarMenu(); enterToContinue(); }
                case 7 -> tambahMember();
                case 8 -> { tampilkanDaftarMember(); enterToContinue(); }
                case 9 -> { queueSystem.tampilkanLaporan(); enterToContinue(); }
                case 0 -> running = false;
            }
        }
    }

    // ── [POIN 3] helper "enter to continue" ────────────────────────────────
    private void enterToContinue() {
        System.out.print("\nTekan Enter untuk melanjutkan...");
        scanner.nextLine();
    }

    // ── kelola pesanan ──────────────────────────────────────────────────────

    private void prosesPesanan() {
        if (queueSystem.isAntrianKosong()) {
            System.out.println("\n✅ Tidak ada pesanan yang menunggu.");
            enterToContinue();
            return;
        }

        System.out.println("\n⏳ Memproses pesanan paling depan...");
        Order selesai = queueSystem.prosesOrder();

        if (selesai != null) {
            System.out.println("\n========== PESANAN SELESAI ==========");
            System.out.println("Order ID : " + selesai.getOrderId());
            System.out.println("Customer : " + selesai.getCustomerName());
            System.out.println("Telepon  : " + selesai.getCustomerPhone());
            System.out.println("Status   : " + selesai.getStatus());
            System.out.printf ("Total    : Rp %,d%n", selesai.getTotalPrice());
            System.out.println("=====================================");
        }

        // [POIN 3]
        enterToContinue();
    }

    private void lihatAntrian() {
        List<Order> antrian = queueSystem.getAntrian();

        System.out.println("\n========== ANTRIAN AKTIF ==========");
        if (antrian.isEmpty()) {
            System.out.println("Tidak ada pesanan dalam antrian.");
        } else {
            System.out.printf("%-5s %-18s %-12s %-12s %s%n",
                    "No.", "Order ID", "Customer", "Status", "Tipe");
            System.out.println("-".repeat(65));
            int no = 1;
            for (Order order : antrian) {
                System.out.printf("%-5d %-18s %-12s %-12s %s%n",
                        no++,
                        order.getOrderId(),
                        order.getCustomerName(),
                        order.getStatus(),
                        order.isVip() ? "VIP 👑" : "Reguler");
            }
        }
        System.out.println("====================================");

        // [POIN 3]
        enterToContinue();
    }

    // [POIN 6] update status: tampilkan daftar order dulu, baru pilih
    private void updateStatusPesanan() {
        List<Order> semuaOrder = queueSystem.getAllOrders();

        if (semuaOrder.isEmpty()) {
            System.out.println("\n❌ Belum ada pesanan sama sekali.");
            enterToContinue();
            return;
        }

        System.out.println("\n========== DAFTAR SEMUA PESANAN ==========");
        System.out.printf("%-5s %-20s %-15s %-12s %s%n",
                "No.", "Order ID", "Customer", "Status", "Tipe");
        System.out.println("-".repeat(68));
        int no = 1;
        for (Order o : semuaOrder) {
            System.out.printf("%-5d %-20s %-15s %-12s %s%n",
                    no++,
                    o.getOrderId(),
                    o.getCustomerName(),
                    o.getStatus(),
                    o.isVip() ? "VIP 👑" : "Reguler");
        }
        System.out.println("-".repeat(68));

        System.out.print("Pilih nomor pesanan (0 = batal): ");
        int pilihan = inputAngka(0, semuaOrder.size());
        if (pilihan == 0) return;

        Order order = semuaOrder.get(pilihan - 1);

        System.out.println("\nOrder    : " + order.getOrderId() + " (" + order.getCustomerName() + ")");
        System.out.println("Status saat ini: " + order.getStatus());
        System.out.println("Pilih status baru:");
        System.out.println("1. COOKING");
        System.out.println("2. DELIVERING");
        System.out.println("3. DONE");
        System.out.println("0. Batal");
        System.out.print("Pilih: ");

        int pilihanStatus = inputAngka(0, 3);
        if (pilihanStatus == 0) return;

        OrderStatus statusBaru = switch (pilihanStatus) {
            case 1 -> OrderStatus.COOKING;
            case 2 -> OrderStatus.DELIVERING;
            case 3 -> OrderStatus.DONE;
            default -> null;
        };

        boolean berhasil = order.updateStatus(statusBaru);
        if (berhasil) {
            System.out.println("✅ Status order " + order.getOrderId() + " diperbarui ke " + statusBaru + ".");
        } else {
            System.out.println("❌ Gagal update status. Order sudah DONE atau CANCELLED.");
        }

        // [POIN 3]
        enterToContinue();
    }

    // ── kelola menu makanan ─────────────────────────────────────────────────

    // [POIN 7] tambahMenu: tampilkan menu yang sudah ada dulu
    private void tambahMenu() {
        System.out.println("\n========== TAMBAH MENU BARU ==========");

        // tampilkan menu yang sudah ada agar tidak bingung
        System.out.println("Menu yang sudah ada saat ini:");
        tampilkanDaftarMenu();

        System.out.print("ID Menu baru (contoh: M08): ");
        String id = scanner.nextLine().trim().toUpperCase();

        // cegah duplikat ID
        if (cariMenuItem(id) != null) {
            System.out.println("❌ ID menu sudah ada. Gunakan ID lain.");
            enterToContinue();
            return;
        }

        System.out.print("Nama menu: ");
        String nama = scanner.nextLine().trim();

        System.out.print("Harga (Rp): ");
        int harga = inputAngka(1000, 500000);

        System.out.print("Waktu masak (menit): ");
        int waktu = inputAngka(1, 120);

        menuList.add(new MenuItem(id, nama, harga, waktu));
        System.out.println("✅ Menu '" + nama + "' berhasil ditambahkan.");

        // [POIN 3]
        enterToContinue();
    }

    private void editMenu() {
        tampilkanDaftarMenu();
        System.out.print("Masukkan ID menu yang ingin diedit: ");
        String id = scanner.nextLine().trim().toUpperCase();

        MenuItem item = cariMenuItem(id);
        if (item == null) {
            System.out.println("❌ ID menu tidak ditemukan.");
            enterToContinue();
            return;
        }

        System.out.println("Menu ditemukan: " + item.getName() + " | Rp " + String.format("%,d", item.getPrice()));
        System.out.println("Yang ingin diubah:");
        System.out.println("1. Nama");
        System.out.println("2. Harga");
        System.out.println("3. Nama & Harga");
        System.out.println("0. Batal");
        System.out.print("Pilih: ");

        int pilihan = inputAngka(0, 3);
        switch (pilihan) {
            case 1 -> {
                System.out.print("Nama baru: ");
                String namaBaru = scanner.nextLine().trim();
                item.setName(namaBaru);
                System.out.println("✅ Nama berhasil diubah ke '" + namaBaru + "'.");
            }
            case 2 -> {
                System.out.print("Harga baru (Rp): ");
                int hargaBaru = inputAngka(1000, 500000);
                item.setPrice(hargaBaru);
                System.out.println("✅ Harga berhasil diubah ke Rp " + String.format("%,d", hargaBaru) + ".");
            }
            case 3 -> {
                System.out.print("Nama baru: ");
                String namaBaru = scanner.nextLine().trim();
                System.out.print("Harga baru (Rp): ");
                int hargaBaru = inputAngka(1000, 500000);
                item.setName(namaBaru);
                item.setPrice(hargaBaru);
                System.out.println("✅ Menu berhasil diperbarui.");
            }
            case 0 -> System.out.println("Edit dibatalkan.");
        }

        // [POIN 3]
        enterToContinue();
    }

    private void tampilkanDaftarMenu() {
        System.out.println("\n========== DAFTAR MENU ==========");
        System.out.printf("%-5s %-22s %-12s %s%n", "ID", "Nama", "Harga", "Waktu Masak");
        System.out.println("-".repeat(55));
        for (MenuItem item : menuList) {
            System.out.printf("%-5s %-22s Rp%-10s %d menit%n",
                    item.getId(),
                    item.getName(),
                    String.format("%,d", item.getPrice()),
                    item.getCookTime());
        }
        System.out.println("-".repeat(55));
        System.out.println("Total: " + menuList.size() + " item");
    }

    // ── kelola member ───────────────────────────────────────────────────────

    private void tambahMember() {
        System.out.println("\n========== TAMBAH MEMBER BARU ==========");

        System.out.print("Nama member: ");
        String nama = scanner.nextLine().trim();

        System.out.print("Nomor telepon (08xx): ");
        String telepon = inputTelepon();

        System.out.print("Durasi membership (bulan, 1-24): ");
        int bulan = inputAngka(1, 24);

        LocalDate expiredDate = LocalDate.now().plusMonths(bulan);
        String memberId = String.format("MBR%03d", memberCounter++);

        memberList.add(new Member(memberId, nama, telepon, expiredDate));

        System.out.println("\n✅ Member berhasil didaftarkan!");
        System.out.println("Member ID  : " + memberId);
        System.out.println("Nama       : " + nama);
        System.out.println("Berlaku s/d: " + expiredDate);

        // [POIN 3]
        enterToContinue();
    }

    private void tampilkanDaftarMember() {
        System.out.println("\n========== DAFTAR MEMBER ==========");
        System.out.printf("%-8s %-18s %-15s %-12s %s%n",
                "ID", "Nama", "Telepon", "Expired", "Status");
        System.out.println("-".repeat(70));
        for (Member member : memberList) {
            String status = member.isActive() ? "✅ Aktif" : "❌ Expired";
            System.out.printf("%-8s %-18s %-15s %-12s %s%n",
                    member.getMemberId(),
                    member.getName(),
                    member.getPhone(),
                    member.getExpiredDate(),
                    status);
        }
        System.out.println("-".repeat(70));
        System.out.println("Total: " + memberList.size() + " member");
    }

    // ── helper ──────────────────────────────────────────────────────────────

    private int inputAngka(int min, int max) {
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

    private String inputTelepon() {
        while (true) {
            String phone = scanner.nextLine().trim();
            if (phone.matches("08\\d{8,11}")) return phone;
            System.out.print("Format salah (contoh: 08123456789), coba lagi: ");
        }
    }

    private MenuItem cariMenuItem(String id) {
        for (MenuItem item : menuList) {
            if (item.getId().equalsIgnoreCase(id)) return item;
        }
        return null;
    }
}