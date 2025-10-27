package Src.warehouse.planning.adapter;

import Src.warehouse.planning.AllocationRow;

/**
 * Adaptador que expõe AllocationRow no contrato AllocationView.
 * Compatível com AllocationRow que usa campos públicos (sem getters).
 */
public class AllocationRowView implements AllocationView {
    private final AllocationRow row;

    public AllocationRowView(AllocationRow row) {
        this.row = row;
    }

    @Override
    public String orderId() { return row.orderId; }

    @Override
    public int lineNo() { return row.lineNo; }

    @Override
    public String sku() { return row.sku; }

    @Override
    public int qty() { return row.qty; }

    @Override
    public String boxId() { return row.boxId; }

    @Override
    public int aisle() { return row.aisleIndex; }

    @Override
    public int bay() { return row.bayNumber; }
}
