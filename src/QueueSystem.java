import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;
import java.util.List;

public class QueueSystem {
    private Queue<Order> regularQueue;
    private List<Order> allOrders;

    public QueueSystem() {
        this.regularQueue = new LinkedList<>();
        this.allOrders = new ArrayList<>();
    }

    public void tambahOrder(Order order) {
        regularQueue.add(order);
        allOrders.add(order);
    }

    public Order prosesOrder() {
        if (regularQueue.isEmpty()) {
            return null;
        }

        Order order = regularQueue.poll(); // ambil order paling depan
        order.updateStatus(OrderStatus.COOKING);

        // simulasi delay 20%
        double chance = Math.random();
        if (chance < 0.2) {
            int delay = (int)(Math.random() * 11) + 5; // delay 5-15 menit
            System.out.println("⚠️  Dapur sedang ramai! Delay " + delay + " menit.");
            order.getTimeline().add(new TimelineEvent(
                    OrderStatus.COOKING,
                    "Delay " + delay + " menit karena dapur ramai"
            ));
        }

        order.updateStatus(OrderStatus.DELIVERING);
        order.updateStatus(OrderStatus.DONE);
        return order;
    }

    public Order cariOrder(String orderId) {
        for (Order order : allOrders) {
            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }
        return null; // tidak ditemukan
    }

    public List<Order> getAntrian() {
        return new ArrayList<>(regularQueue);
    }

    public void tampilkanLaporan() {
        int total = allOrders.size();
        int done = 0, cancelled = 0, aktif = 0;
        long totalMenitVip = 0, totalMenitReguler = 0;
        int countVip = 0, countReguler = 0;

        for (Order order : allOrders) {
            if (order.getStatus() == OrderStatus.DONE) {
                done++;
                if (order.isVip()) {
                    totalMenitVip += order.getEstimasiMenit();
                    countVip++;
                } else {
                    totalMenitReguler += order.getEstimasiMenit();
                    countReguler++;
                }
            } else if (order.getStatus() == OrderStatus.CANCELLED) {
                cancelled++;
            } else {
                aktif++;
            }
        }

        double persen = total == 0 ? 0 : (done * 100.0 / total);

        System.out.println("\n========== LAPORAN EFISIENSI ==========");
        System.out.println("Total order masuk  : " + total);
        System.out.println("Selesai (DONE)     : " + done);
        System.out.println("Dibatalkan         : " + cancelled);
        System.out.println("Masih aktif        : " + aktif);
        System.out.printf ("Tingkat keberhasilan: %.1f%%%n", persen);
        System.out.println("---------------------------------------");

        if (countVip > 0) {
            System.out.println("Rata-rata estimasi VIP     : " + (totalMenitVip / countVip) + " menit");
        } else {
            System.out.println("Rata-rata estimasi VIP     : belum ada data");
        }

        if (countReguler > 0) {
            System.out.println("Rata-rata estimasi Reguler : " + (totalMenitReguler / countReguler) + " menit");
        } else {
            System.out.println("Rata-rata estimasi Reguler : belum ada data");
        }
        System.out.println("=======================================\n");
    }

    public boolean isAntrianKosong() {
        return regularQueue.isEmpty();
    }

    public List<Order> getAllOrders() {
        return allOrders;
    }
}
