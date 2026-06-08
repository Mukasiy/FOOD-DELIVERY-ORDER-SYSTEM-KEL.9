import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String orderId;
    private String customerName;
    private String customerPhone;
    private List<OrderItem> items;
    private OrderStatus status;
    private boolean isVip;
    private double distance;
    private int deliveryFee;
    private int totalPrice;
    private int estimasiMenit;
    private List<TimelineEvent> timeline;
    private LocalDateTime orderTime;

    public Order(String customerName, String customerPhone,
                 List<OrderItem> items, boolean isVip, double distance) {
        this.orderId = generateOrderId();
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.items = items;
        this.isVip = isVip;
        this.distance = distance;
        this.status = OrderStatus.PENDING;
        this.orderTime = LocalDateTime.now();
        this.timeline = new ArrayList<>();
        this.deliveryFee = hitungOngkir();
        this.totalPrice = hitungTotal();
        this.estimasiMenit = hitungEstimasi();
        timeline.add(new TimelineEvent(OrderStatus.PENDING, "Pesanan masuk"));
    }

    private String generateOrderId() {
        String date = java.time.LocalDate.now()
                .toString()
                .replace("-", "");
        int random = (int)(Math.random() * 9000) + 1000;
        return "ORD-" + date + "-" + random;
    }

    private int hitungOngkir() {
        int ongkir = (int)(distance * 2000);
        if (ongkir < 5000) ongkir = 5000;
        if (isVip) ongkir = (int)(ongkir * 0.8);
        return ongkir;
    }

    private int hitungTotal() {
        int subtotal = 0;
        for (OrderItem item : items) {
            subtotal += item.getSubtotal();
        }
        return subtotal + deliveryFee;
    }

    private int hitungEstimasi() {
        int maxCookTime = 0;
        for (OrderItem item : items) {
            int cookTime = item.getMenu().getCookTime();
            if (cookTime > maxCookTime) {
                maxCookTime = cookTime;
            }
        }
        int waktuAntar = (int)(distance * 3);
        if (waktuAntar < 10) waktuAntar = 10;
        int total = maxCookTime + waktuAntar;
        if (isVip) total -= 10;
        if (total < 15) total = 15;
        return total;
    }

    public boolean updateStatus(OrderStatus statusBaru) {
        // cek urutan status tidak boleh loncat
        if (status == OrderStatus.DONE || status == OrderStatus.CANCELLED) {
            return false;
        }
        this.status = statusBaru;
        String note = switch (statusBaru) {
            case COOKING    -> "Pesanan mulai dimasak";
            case DELIVERING -> "Pesanan sedang diantar";
            case DONE       -> "Pesanan selesai diterima";
            case CANCELLED  -> "Pesanan dibatalkan";
            default         -> "";
        };
        timeline.add(new TimelineEvent(statusBaru, note));
        return true;
    }

    public boolean cancel() {
        if (status == OrderStatus.PENDING || status == OrderStatus.COOKING) {
            return updateStatus(OrderStatus.CANCELLED);
        }
        return false; // tidak bisa cancel kalau sudah DELIVERING atau DONE
    }

    public String getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public List<OrderItem> getItems() { return items; }
    public OrderStatus getStatus() { return status; }
    public boolean isVip() { return isVip; }
    public double getDistance() { return distance; }
    public int getDeliveryFee() { return deliveryFee; }
    public int getTotalPrice() { return totalPrice; }
    public int getEstimasiMenit() { return estimasiMenit; }
    public List<TimelineEvent> getTimeline() { return timeline; }
    public LocalDateTime getOrderTime() { return orderTime; }
}