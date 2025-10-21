package warehouse.util;

import warehouse.model.Bay;
import warehouse.model.Wagon;

import java.util.*;

public class WarehouseOperations {

    private final WarehouseData data = WarehouseDataHolder.getInstance().getData();

    public void unloadWagons() {
        List<Wagon> wagons = data.getWagons();

        for (Wagon wagon : wagons) {
            if (!data.isKnownSku(wagon.getSku())) {
                System.out.println("Erro: SKU desconhecido " + wagon.getSku() + " no wagon " + wagon.getWagonId());
                continue;
            }

            Bay bay = findBayForSku(wagon.getSku());
            if (bay == null) {
                System.out.println("Erro: Não há baia disponível para box " + wagon.getBoxId());
                continue;
            }

            if (!bay.addBoxId(wagon.getBoxId())) {
                Bay alternative = findBayForSku(wagon.getSku()); // try again in case it just filled
                if (alternative == null || !alternative.addBoxId(wagon.getBoxId())) {
                    System.out.println("Erro: Baia cheia para box " + wagon.getBoxId());
                }
            }
        }

        sortBaysFEFO(data.getBays());
    }

    private Bay findBayForSku(String sku) {
        List<Bay> bays = data.getBays();

        // Prefer an existing SKU bay with space; deterministic tiebreaks
        Optional<Bay> existing = bays.stream()
                .filter(b -> sku.equals(b.getSku()))
                .filter(b -> b.getBoxIds().size() < b.getCapacityBoxes())
                .sorted(Comparator
                        .comparingInt((Bay b) -> b.getCapacityBoxes() - b.getBoxIds().size()) // most free space first
                        .thenComparingInt(Bay::getAisleIndex)
                        .thenComparingInt(Bay::getBayNumber))
                .findFirst();

        if (existing.isPresent()) return existing.get();

        // Otherwise allocate an empty bay and assign SKU
        Optional<Bay> empty = bays.stream()
                .filter(b -> b.getSku() == null || b.getSku().isEmpty())
                .sorted(Comparator
                        .comparingInt(Bay::getCapacityBoxes) // small first to pack tightly
                        .thenComparingInt(Bay::getAisleIndex)
                        .thenComparingInt(Bay::getBayNumber))
                .findFirst();

        if (empty.isPresent()) {
            Bay b = empty.get();
            b.setSku(sku);
            return b;
        }

        return null;
    }

    private void sortBaysFEFO(List<Bay> bays) {
        Map<String, Wagon> byId = new HashMap<>();
        for (Wagon w : data.getWagons()) byId.put(w.getBoxId(), w);

        Comparator<String> cmp = (id1, id2) -> {
            Wagon w1 = byId.get(id1);
            Wagon w2 = byId.get(id2);
            if (w1 == null || w2 == null) return 0;

            if (w1.getExpiryDate() != null || w2.getExpiryDate() != null) {
                if (w1.getExpiryDate() == null) return 1;
                if (w2.getExpiryDate() == null) return -1;
                int exp = w1.getExpiryDate().compareTo(w2.getExpiryDate());
                if (exp != 0) return exp;
            }

            if (w1.getReceivedAt() != null || w2.getReceivedAt() != null) {
                if (w1.getReceivedAt() == null) return 1;
                if (w2.getReceivedAt() == null) return -1;
                int rec = w1.getReceivedAt().compareTo(w2.getReceivedAt());
                if (rec != 0) return rec;
            }

            return w1.getBoxId().compareTo(w2.getBoxId());
        };

        for (Bay bay : bays) {
            List<String> sorted = new ArrayList<>(bay.getBoxIds());
            sorted.sort(cmp);
            bay.setBoxIds(sorted);
        }
    }

    public List<String> dispatch(String sku, int quantity) {
        List<String> dispatchedBoxes = new ArrayList<>();
        int remaining = quantity;

        // collect bays for sku
        List<Bay> skuBays = new ArrayList<>();
        for (Bay bay : data.getBays()) {
            if (sku.equals(bay.getSku()) && !bay.getBoxIds().isEmpty()) {
                skuBays.add(bay);
            }
        }
        // if you rely on “bays already ordered”, keep this; otherwise we can sort FEFO later
        skuBays.sort(Comparator.comparingInt(Bay::getBayNumber));

        for (Bay bay : skuBays) {
            int idx = 0;
            while (remaining > 0 && idx < bay.getBoxIds().size()) {
                String boxId = bay.getBoxIds().get(idx);
                Wagon w = data.getWagonByBoxId(boxId);
                if (w == null) { idx++; continue; }

                int take = Math.min(remaining, Math.max(0, w.getQuantity()));
                if (take <= 0) { idx++; continue; }

                // record the box selected (once per fragment is fine for now)
                dispatchedBoxes.add(boxId);

                int after = w.getQuantity() - take;
                data.setWagonQuantity(boxId, after);     // see fix #2 below

                remaining -= take;

                if (after == 0) {
                    // remove empty box only now
                    bay.removeBoxId(idx);
                } else {
                    idx++; // move to next box
                }
            }
            if (remaining == 0) break;
        }

        if (remaining > 0) {
            System.out.println("Aviso: stock insuficiente para SKU " + sku);
        }
        return dispatchedBoxes;
    }


    public boolean relocateBox(String boxId, int newAisleIndex, int newBayNumber) {
        Wagon wagon = data.getWagonByBoxId(boxId);
        Bay oldBay = data.getBayByBoxId(boxId);
        if (wagon == null || oldBay == null) return false;

        oldBay.removeBoxId(oldBay.getBoxIds().indexOf(boxId));


        Bay newBay = data.getBay(data.getWarehouseId(), newAisleIndex, newBayNumber);
        if (newBay == null) return false;

        // Inserir mantendo FEFO/FIFO
        List<String> temp = new ArrayList<>(newBay.getBoxIds());
        temp.add(boxId);
        temp.sort((id1, id2) -> {
            Wagon w1 = data.getWagonByBoxId(id1);
            Wagon w2 = data.getWagonByBoxId(id2);
            if (w1 == null || w2 == null) return 0;

            if (w1.getExpiryDate() != null || w2.getExpiryDate() != null) {
                if (w1.getExpiryDate() == null) return 1;
                if (w2.getExpiryDate() == null) return -1;
                int cmp = w1.getExpiryDate().compareTo(w2.getExpiryDate());
                if (cmp != 0) return cmp;
            }

            int cmpReceived = w1.getReceivedAt().compareTo(w2.getReceivedAt());
            if (cmpReceived != 0) return cmpReceived;

            return w1.getBoxId().compareTo(w2.getBoxId());
        });

        newBay.setBoxIds(temp);

        // Atualizar o SKU da baia caso estivesse vazia
        if (newBay.getSku() == null || newBay.getSku().isEmpty()) {
            newBay.setSku(wagon.getSku());
        }
        return true;
    }
}