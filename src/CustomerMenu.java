import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CustomerMenu {
    private QueueSystem queueSystem;
    private List<MenuItem> menuList;
    private List<Member> memberList;
    private Scanner scanner;

    public CustomerMenu(QueueSystem queueSystem, List<MenuItem> menuList,
                        List<Member> memberList, Scanner scanner) {
        this.queueSystem = queueSystem;
        this.menuList = menuList;
        this.memberList = memberList;
        this.scanner = scanner;
    }

    public void tampilkan() {
        boolean running = true;
        while (running) {
            System.out.println("\n========== MENU CUSTOMER ==========");
            System.out.println("1. Buat Pesanan");
            System.out.println("2. Cek Status Pesanan");
            System.out.println("3. Cancel Pesanan");
            System.out.println("0. Kembali");
            System.out.print("Pilih: ");

            int pilihan = inputAngka(0, 3);
            switch (pilihan) {
                case 1 -> buatPesanan();
                case 2 -> cekStatus();
                case 3 -> cancelPesanan();
                case 0 -> running = false;
            }
        }
    }

    // ── [POIN 3] helper "enter to continue" ────────────────────────────────
    private void enterToContinue() {
        System.out.print("\nTekan Enter untuk melanjutkan...");
        scanner.nextLine();
    }

    // ── input helpers ────────────────────────────────────────────────────────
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

    private double inputDesimal(double min, double max) {
        while (true) {
            try {
                double angka = Double.parseDouble(scanner.nextLine().trim());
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

    // ── [POIN 2] tampil menu tanpa ID, pakai nomor urut ─────────────────────
    private void tampilkanDaftarMenuCustomer() {
        System.out.println("\n========== DAFTAR MENU ==========");
        System.out.printf("%-5s %-20s %-12s %s%n", "No.", "Nama", "Harga", "Estimasi Masak");
        System.out.println("-".repeat(55));
        int no = 1;
        for (MenuItem item : menuList) {
            System.out.printf("%-5d %-20s Rp%-10d %d menit%n",
                    no++,
                    item.getName(),
                    item.getPrice(),
                    item.getCookTime()
            );
        }
        System.out.println("-".repeat(55));
    }

    private void buatPesanan() {
        System.out.println("\n========== BUAT PESANAN ==========");

        // input nama
        System.out.print("Nama kamu: ");
        String nama = scanner.nextLine().trim();

        // input telepon
        System.out.print("Nomor telepon (08xx): ");
        String telepon = inputTelepon();

        // [POIN 4] cek member VIP — jawab "ya" / "tidak"
        boolean isVip = false;
        System.out.print("Punya ID Member? (ya/tidak): ");
        String jawabMember = scanner.nextLine().trim().toLowerCase();
        if (jawabMember.equals("ya")) {
            System.out.print("Masukkan ID Member: ");
            String inputMember = scanner.nextLine().trim();
            Member member = cariMember(inputMember);
            if (member == null) {
                System.out.println("❌ ID Member tidak ditemukan. Lanjut sebagai Reguler.");
            } else if (!member.isActive()) {
                System.out.println("❌ Member kamu sudah expired. Lanjut sebagai Reguler.");
            } else {
                isVip = true;
                System.out.println("✅ Member aktif! Kamu dapat diskon ongkir 20% & estimasi lebih cepat.");
            }
        }

        // [POIN 2] pilih menu pakai nomor urut
        List<OrderItem> items = new ArrayList<>();
        tampilkanDaftarMenuCustomer();
        boolean pilihMenu = true;
        while (pilihMenu) {
            System.out.print("Pilih nomor menu (1-" + menuList.size() + "): ");
            int noMenu = inputAngka(1, menuList.size());
            MenuItem menuDipilih = menuList.get(noMenu - 1);

            System.out.print("Jumlah (1-10): ");
            int qty = inputAngka(1, 10);
            items.add(new OrderItem(menuDipilih, qty));
            System.out.println("✅ " + menuDipilih.getName() + " x" + qty + " ditambahkan.");

            System.out.print("Tambah item lagi? (y/n): ");
            String lagi = scanner.nextLine().trim();
            if (lagi.equalsIgnoreCase("n")) pilihMenu = false;
        }

        // input jarak
        System.out.print("Jarak pengiriman (0.1 - 20 km): ");
        double jarak = inputDesimal(0.1, 20.0);

        // buat order
        Order order = new Order(nama, telepon, items, isVip, jarak);
        queueSystem.tambahOrder(order);

        // [POIN 5] ringkasan lengkap dengan rincian item dan subtotal
        System.out.println("\n========== RINGKASAN PESANAN ==========");
        System.out.println("Order ID     : " + order.getOrderId());
        System.out.println("Nama         : " + order.getCustomerName());
        System.out.println("Tipe         : " + (order.isVip() ? "VIP 👑" : "Reguler"));
        System.out.println("Status       : " + order.getStatus());
        System.out.println("\n--- Rincian Item ---");
        System.out.printf("%-22s %5s  %12s%n", "Nama Menu", "Qty", "Subtotal");
        System.out.println("-".repeat(42));
        for (OrderItem item : order.getItems()) {
            System.out.printf("%-22s x%-4d  Rp%,10d%n",
                    item.getMenu().getName(),
                    item.getQty(),
                    item.getSubtotal());
        }
        System.out.println("-".repeat(42));
        int subtotalMakanan = order.getTotalPrice() - order.getDeliveryFee();
        System.out.printf("%-27s Rp%,10d%n", "Subtotal makanan :", subtotalMakanan);
        System.out.printf("%-27s Rp%,10d%n", "Ongkos kirim      :", order.getDeliveryFee());
        System.out.println("-".repeat(42));
        System.out.printf("%-27s Rp%,10d%n", "TOTAL             :", order.getTotalPrice());
        System.out.println("========================================");
        System.out.println("Estimasi tiba  : " + order.getEstimasiMenit() + " menit");
        System.out.println("========================================");

        // [POIN 3] tahan di layar sampai enter
        enterToContinue();
    }

    // [POIN 1] cek status: tampilkan semua order milik customer, pilih nomor
    private void cekStatus() {
        List<Order> semuaOrder = queueSystem.getAllOrders();

        if (semuaOrder.isEmpty()) {
            System.out.println("\n❌ Belum ada pesanan sama sekali.");
            enterToContinue();
            return;
        }

        System.out.println("\n========== DAFTAR PESANAN ==========");
        System.out.printf("%-5s %-20s %-15s %-12s%n", "No.", "Order ID", "Customer", "Status");
        System.out.println("-".repeat(55));
        int no = 1;
        for (Order o : semuaOrder) {
            System.out.printf("%-5d %-20s %-15s %-12s%n",
                    no++,
                    o.getOrderId(),
                    o.getCustomerName(),
                    o.getStatus());
        }
        System.out.println("-".repeat(55));

        System.out.print("Pilih nomor pesanan (0 = batal): ");
        int pilihan = inputAngka(0, semuaOrder.size());
        if (pilihan == 0) return;

        Order order = semuaOrder.get(pilihan - 1);

        System.out.println("\n========== STATUS PESANAN ==========");
        System.out.println("Order ID : " + order.getOrderId());
        System.out.println("Nama     : " + order.getCustomerName());
        System.out.println("Status   : " + order.getStatus());
        System.out.printf ("Total    : Rp %,d%n", order.getTotalPrice());
        System.out.println("\n--- Timeline ---");
        for (TimelineEvent event : order.getTimeline()) {
            System.out.println("[" + event.getTimestamp() + "] "
                    + event.getStatus() + " - " + event.getNote());
        }
        System.out.println("====================================");

        // [POIN 3] tahan di layar sampai enter
        enterToContinue();
    }

    // [POIN 1] cancel: tampilkan semua order, pilih nomor
    private void cancelPesanan() {
        List<Order> semuaOrder = queueSystem.getAllOrders();

        if (semuaOrder.isEmpty()) {
            System.out.println("\n❌ Belum ada pesanan sama sekali.");
            enterToContinue();
            return;
        }

        System.out.println("\n========== DAFTAR PESANAN ==========");
        System.out.printf("%-5s %-20s %-15s %-12s%n", "No.", "Order ID", "Customer", "Status");
        System.out.println("-".repeat(55));
        int no = 1;
        for (Order o : semuaOrder) {
            System.out.printf("%-5d %-20s %-15s %-12s%n",
                    no++,
                    o.getOrderId(),
                    o.getCustomerName(),
                    o.getStatus());
        }
        System.out.println("-".repeat(55));

        System.out.print("Pilih nomor pesanan yang ingin dicancel (0 = batal): ");
        int pilihan = inputAngka(0, semuaOrder.size());
        if (pilihan == 0) return;

        Order order = semuaOrder.get(pilihan - 1);

        boolean berhasil = order.cancel();
        if (berhasil) {
            System.out.println("✅ Pesanan " + order.getOrderId() + " berhasil dibatalkan.");
        } else {
            System.out.println("❌ Pesanan tidak bisa dicancel (status: " + order.getStatus() + ").");
        }

        // [POIN 3] tahan di layar sampai enter
        enterToContinue();
    }

    private Member cariMember(String memberId) {
        for (Member member : memberList) {
            if (member.getMemberId().equals(memberId)) return member;
        }
        return null;
    }
}