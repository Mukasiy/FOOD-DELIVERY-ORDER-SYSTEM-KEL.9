public class OrderItem {
    private MenuItem menu;
    private int qty;

    public OrderItem(MenuItem menu, int qty) {
        this.menu = menu;
        this.qty = qty;
    }

    public MenuItem getMenu() {
        return menu;
    }

    public int getQty() {
        return qty;
    }

    public int getSubtotal() {
        return menu.getPrice() * qty;
    }
}