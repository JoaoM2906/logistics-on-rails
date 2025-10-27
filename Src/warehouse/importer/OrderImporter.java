package Src.warehouse.importer;

import Src.warehouse.model.Order;
import Src.warehouse.util.ValidationUtils;
import Src.warehouse.util.WarehouseData;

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
    protected final void addToData(Order order, WarehouseData data) {
        data.addOrder(order);
    }

    @Override
    protected final String normalizeDateTime(String dateTimeStr) {
        if (dateTimeStr.contains("T")) {
            return dateTimeStr.substring(0, 10); // Truncate to YYYY-MM-DD
        }
        return dateTimeStr;
    }
}

class OrderValidator implements Validator<Order>, AbstractCsvImporterValidator<Order> {
    private AbstractCsvImporter<Order> importer;

    @Override
    public final void setImporter(AbstractCsvImporter<Order> importer) {
        this.importer = importer;
    }

    @Override
    public final Order validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 3, lineNum, filePath, errors)) return null;
        String orderId = fields[0].trim();
        LocalDate dueDate = ValidationUtils.parseOptionalDate(importer.normalizeDateTime(fields[1].trim()), "dueDate", lineNum, filePath, errors);
        if (dueDate == null) return null;
        String priority = fields[2].trim();
        return new Order(orderId, dueDate, priority);
    }
}