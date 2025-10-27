package Src.warehouse.planning.model;

import java.util.ArrayList;
import java.util.List;

public class TrolleyBatch {
    private final int id;
    private final double capacityKg;
    private double usedKg;
    private final List<PickingLine> lines = new ArrayList<>();

    public TrolleyBatch(int id, double capacityKg) {
        this.id = id;
        this.capacityKg = capacityKg;
        this.usedKg = 0.0;
    }

    public boolean canFit(double weightKg) {
        return usedKg + weightKg <= capacityKg + 1e-9;
    }

    public void addLine(PickingLine line) {
        this.lines.add(line);
        this.usedKg += line.getWeightKg();
    }

    public double utilisation() {
        if (capacityKg <= 0) return 0.0;
        return usedKg / capacityKg;
    }

    public int getId() { return id; }
    public double getCapacityKg() { return capacityKg; }
    public double getUsedKg() { return usedKg; }
    public List<PickingLine> getLines() { return lines; }
}
