package Src.warehouse.planning.adapter;

public interface AllocationView {
    String orderId();
    int lineNo();
    String sku();
    int qty();
    String boxId();
    int aisle();
    int bay();
}
