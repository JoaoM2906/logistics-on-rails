package warehouse.util;

import warehouse.model.Bay;
import warehouse.model.Wagon;
import java.util.*;

public class WarehouseOperations {

    private final WarehouseData data = WarehouseDataHolder.getInstance().getData();

    /**
     * Descarrega os wagons nas baias existentes.
     * Respeita a capacidade das baias e mantém os boxIds ordenados por FEFO/FIFO.
     */
    public void unloadWagons() {
        List<Bay> bays = data.getBays();
        List<Wagon> wagons = data.getWagons();

        for (Wagon wagon : wagons) {
            // 1. Validação
            if (!data.isKnownSku(wagon.getSku())) {
                System.out.println("Erro: SKU desconhecido " + wagon.getSku() + " no wagon " + wagon.getWagonId());
                continue;
            }

            // 2. Encontrar baia adequada para o SKU (ou criar nova)
            Bay targetBay = findBayForSku(wagon.getSku());
            if (targetBay == null) {
                System.out.println("Erro: Não há baia disponível para box " + wagon.getBoxId());
                continue;
            }

            // 3. Adicionar boxId à baia
            if (!targetBay.addBoxId(wagon.getBoxId())) {
                System.out.println("Erro: Baia cheia para box " + wagon.getBoxId());

            }
        }

        // 4. Ordenar cada baia após descarregamento
        sortBaysFEFO(bays, wagons);
    }

    /**
     * Ordena todas as baias de acordo com FEFO/FIFO.
     */
    private void sortBaysFEFO(List<Bay> bays, List<Wagon> wagons) {
        Map<String, Wagon> boxIdToWagon = new HashMap<>();
        for (Wagon w : wagons) {
            boxIdToWagon.put(w.getBoxId(), w);
        }

        for (Bay bay : bays) {
            List<String> sortedBoxIds = new ArrayList<>(bay.getBoxIds());
            sortedBoxIds.sort((id1, id2) -> {
                Wagon w1 = boxIdToWagon.get(id1);
                Wagon w2 = boxIdToWagon.get(id2);
                if (w1 == null || w2 == null) return 0;

                // FEFO — expiryDate (mais próximo primeiro)
                if (w1.getExpiryDate() != null && w2.getExpiryDate() != null) {
                    int cmp = w1.getExpiryDate().compareTo(w2.getExpiryDate());
                    if (cmp != 0) return cmp;
                } else if (w1.getExpiryDate() != null) return -1;
                else if (w2.getExpiryDate() != null) return 1;

                // FIFO — receivedAt (mais antigo primeiro)
                int cmpReceived = w1.getReceivedAt().compareTo(w2.getReceivedAt());
                if (cmpReceived != 0) return cmpReceived;

                // Desempate — boxId ascendente
                return w1.getBoxId().compareTo(w2.getBoxId());
            });

            bay.setBoxIds(sortedBoxIds);
        }
    }

    /**
     * Encontra uma baia adequada para o SKU (ou atribui uma nova).
     */
    private Bay findBayForSku(String sku) {
        for (Bay bay : data.getBays()) {
            if (bay.getSku() != null && bay.getSku().equals(sku)
                    && bay.getBoxIds().size() < bay.getCapacityBoxes()) {
                return bay;
            }
        }

        // Se não existir, tenta encontrar uma baia livre (sem SKU)
        for (Bay bay : data.getBays()) {
            if (bay.getSku() == null || bay.getSku().isEmpty()) {
                bay.setSku(sku);
                return bay;
            }
        }

        return null; // nenhuma disponível
    }
    /**
     * Despacha (expede) caixas de um determinado SKU.
     * Consome sempre do "front" das baias, respeitando FEFO/FIFO.
     * Suporta expedições parciais em múltiplas baias.
     */
    public List<String> dispatch(String sku, int quantity) {
        List<String> dispatchedBoxes = new ArrayList<>();

        // Encontrar todas as baias do SKU em ordem ascendente
        List<Bay> skuBays = new ArrayList<>();
        for (Bay bay : data.getBays()) {
            if (sku.equals(bay.getSku()) && !bay.getBoxIds().isEmpty()) {
                skuBays.add(bay);
            }
        }

        skuBays.sort(Comparator.comparing(Bay::getBayId)); // garante ordem crescente

        // Retirar caixas
        for (Bay bay : skuBays) {
            while (!bay.getBoxIds().isEmpty() && dispatchedBoxes.size() < quantity) {
                String boxId = bay.getBoxIds().remove(0); // retira do front (FEFO/FIFO)
                dispatchedBoxes.add(boxId);
            }
            // Baia vazia permanece — não é removida
            if (dispatchedBoxes.size() >= quantity) break;
        }

        if (dispatchedBoxes.size() < quantity) {
            System.out.println("Aviso: stock insuficiente para SKU " + sku);
        }

        return dispatchedBoxes;
    }





}
