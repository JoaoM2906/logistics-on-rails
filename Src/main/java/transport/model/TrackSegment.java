///*
//package transport.model;
//
///**
// * A physical subsection inside a direct connection, with its own length and speed limit.
// * AC: sections must be listed in order — we’ll list these segments in order.
// */
//public class TrackSegment {
//    private final String name;        // e.g., "Campanhã–Ermesinde"
//    private final double lengthKm;    // segment length
//    private final double speedLimitKph;
//
//    public TrackSegment(String name, double lengthKm, double speedLimitKph) {
//        if (name == null || name.isBlank()) throw new IllegalArgumentException("name");
//        if (lengthKm <= 0) throw new IllegalArgumentException("lengthKm must be > 0");
//        if (speedLimitKph <= 0) throw new IllegalArgumentException("speedLimitKph must be > 0");
//        this.name = name.trim();
//        this.lengthKm = lengthKm;
//        this.speedLimitKph = speedLimitKph;
//    }
//
//    public final String name() { return name; }
//    public final double lengthKm() { return lengthKm; }
//    public final double speedLimitKph() { return speedLimitKph; }
//
//    @Override public final String toString() {
//        return name + " (" + lengthKm + " km @ " + speedLimitKph + " km/h)";
//    }
//}
//*/