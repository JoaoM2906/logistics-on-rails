package warehouse.importer;

import warehouse.model.Order;
import warehouse.util.ValidationUtils;
import warehouse.util.WarehouseData;

import java.time.LocalDate;
import java.util.List;

/**
 * Imports orders from orders.csv.
 */
public class OrderImporter extends AbstractCsvImporter<Order> {
    public OrderImporter() {
        super("orders.csv", new OrderValidator());
    }

    @Override
    protected void addToData(Order order, WarehouseData data) {
        data.addOrder(order);
    }
}

class OrderValidator implements Validator<Order> {
    @Override
    public Order validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 3, lineNum, filePath, errors)) return null;
        String orderId = fields[0].trim();
        LocalDate dueDate = ValidationUtils.parseOptionalDate(fields[1].trim(), "dueDate", lineNum, filePath, errors);
        if (dueDate == null) return null;
        String priority = fields[2].trim();
        return new Order(orderId, dueDate, priority);
    }
}