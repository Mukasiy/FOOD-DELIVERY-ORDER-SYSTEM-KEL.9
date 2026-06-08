import java.time.LocalDateTime;

public class TimelineEvent {
    private OrderStatus status;
    private LocalDateTime timestamp;
    private String note;

    public TimelineEvent(OrderStatus status, String note) {
        this.status = status;
        this.timestamp = LocalDateTime.now();
        this.note = note;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getNote() {
        return note;
    }
}