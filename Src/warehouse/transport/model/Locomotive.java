package Src.warehouse.transport.model;

/** Locomotive specs relevant for travel time in USLP03. */
public class Locomotive {
    private final String id;            // e.g., "5607"
    private final String model;         // e.g., "CP Class 5600"
    private final double maxSpeedKph;   // vmax the loco can sustain

    public Locomotive(String id, String model, double maxSpeedKph) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id");
        if (model == null || model.isBlank()) throw new IllegalArgumentException("model");
        if (maxSpeedKph <= 0) throw new IllegalArgumentException("maxSpeedKph must be > 0");
        this.id = id.trim();
        this.model = model.trim();
        this.maxSpeedKph = maxSpeedKph;
    }

    public String id() { return id; }
    public String model() { return model; }
    public double maxSpeedKph() { return maxSpeedKph; }

    @Override public String toString() { return model + " (" + id + "), vmax=" + maxSpeedKph + " km/h"; }
}
