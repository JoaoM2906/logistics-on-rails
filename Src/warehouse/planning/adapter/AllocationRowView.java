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
    public final String orderId() { return row.orderId; }

    @Override
    public final int lineNo() { return row.lineNo; }

    @Override
    public final String sku() { return row.sku; }

    @Override
    public final int qty() { return row.qty; }

    @Override
    public final String boxId() { return row.boxId; }

    @Override
    public final int aisle() { return row.aisleIndex; }

    @Override
    public final int bay() { return row.bayNumber; }
}
