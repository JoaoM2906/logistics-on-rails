package warehouse.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an order from orders.csv.
 */
public final class Order {
    private final String orderId;
    private final LocalDate dueDate;
    private final String priority;
    private final List<OrderLine> lines = new ArrayList<>();

    public Order(String orderId, LocalDate dueDate, String priority) {
        this.orderId = orderId;
        this.dueDate = dueDate;
        this.priority = priority;
    }

    public void addLine(OrderLine line) {
        lines.add(line);
    }

    public String getOrderId() { return orderId; }
    public LocalDate getDueDate() { return dueDate; }
    public String getPriority() { return priority; }
    public List<OrderLine> getLines() { return new ArrayList<>(lines); }
}