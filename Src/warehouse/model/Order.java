package Src.warehouse.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an order from orders.csv.
 */
public class Order {
    private final String orderId;
    private final LocalDate dueDate;
    private final String priority;
    private final List<OrderLine> lines = new ArrayList<>();

    public Order(String orderId, LocalDate dueDate, String priority) {
        this.orderId = orderId;
        this.dueDate = dueDate;
        this.priority = priority;
    }

    public final void addLine(OrderLine line) {
        lines.add(line);
    }

    public final String getOrderId() { return orderId; }
    public final LocalDate getDueDate() { return dueDate; }
    public final String getPriority() { return priority; }
    public final List<OrderLine> getLines() { return new ArrayList<>(lines); }

    @Override
    public final String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", dueDate=" + dueDate +
                ", priority='" + priority + '\'' +
                ", lines=" + lines +
                '}';
    }
}