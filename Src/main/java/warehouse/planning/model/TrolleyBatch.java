package warehouse.planning.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TrolleyBatch {
    private final int id;
    private final double capacityKg;
    private double usedKg;
    private final List<PickingLine> lines;

    public TrolleyBatch(int id, double capacityKg) {
        this.id = id;
        this.capacityKg = capacityKg;
        usedKg = 0.0;
        lines = new ArrayList<>();
    }

    public final boolean canFit(double weightKg) {
        return usedKg + weightKg <= capacityKg + 1e-9;
    }

    public final void addLine(PickingLine line) {
        lines.add(line);
        usedKg += line.getTotalWeightKg();
    }

    public final double utilisation() {
        if (capacityKg <= 0) return 0.0;
        return usedKg / capacityKg;
    }

    public final int getId() { return id; }
    public final double getCapacityKg() { return capacityKg; }
    public final double getUsedKg() { return usedKg; }
    public final List<PickingLine> getLines() { return Collections.unmodifiableList(lines); }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("TrolleyBatch{");
        sb.append("id=").append(id)
                .append(", capacityKg=").append(capacityKg)
                .append(", usedKg=").append(usedKg)
                .append(", lines=");
        if (lines.isEmpty()) {
            sb.append("[]");
        } else {
            sb.append('[');
            for (int i = 0; i < lines.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(lines.get(i));
            }
            sb.append(']');
        }
        sb.append('}');
        return sb.toString();
    }
}
