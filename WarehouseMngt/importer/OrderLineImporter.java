package WarehouseMngt.importer;

import java.util.List;

import WarehouseMngt.model.Order;
import WarehouseMngt.model.OrderLine;
import WarehouseMngt.util.ValidationUtils;
import WarehouseMngt.util.WarehouseData;
import WarehouseMngt.util.WarehouseDataHolder;

/**
 * Imports order lines from order_lines.csv.
 */
public class OrderLineImporter extends AbstractCsvImporter<OrderLine> {
	public OrderLineImporter() {
		super("order_lines.csv", new OrderLineValidator());
	}

	@Override
	protected final void addToData(OrderLine line, WarehouseData data) {
		Order order = data.getOrders().get(line.getOrderId());
		if (order != null) {
			order.addLine(line);
		}
	}
}

class OrderLineValidator implements Validator<OrderLine> {
	@Override
	public final OrderLine validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
		if (!ValidationUtils.validateFieldCount(fields, 4, lineNum, filePath, errors))
			return null;
		String orderId = fields[0].trim();
		Integer lineNo = ValidationUtils.parsePositiveInteger(fields[1].trim(), "lineNo", lineNum, filePath, errors);
		if (lineNo == null)
			return null;
		String sku = fields[2].trim();
		Integer quantity = ValidationUtils.parsePositiveInteger(fields[3].trim(), "qty", lineNum, filePath, errors);
		if (quantity == null)
			return null;
		if (!WarehouseDataHolder.getInstance().getData().getOrders().containsKey(orderId)) {
			errors.add(String.format(
					"ERROR: File '%s', Line %d: orderId '%s' not found in orders.csv. Record was skipped.", filePath,
					lineNum, orderId));
			return null;
		}
		if (!ValidationUtils.validateSku(sku, "orderId " + orderId, lineNum, filePath, errors))
			return null;
		return new OrderLine(orderId, lineNo, sku, quantity);
	}
}
