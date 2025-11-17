//package transport.model;
//
//import warehouse.Domain.Station;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Objects;
//
///**
// * A direct operational connection between two stations (no intermediate stops required).
// * Internally it is composed of ordered track segments with possibly different speed limits.
// */
//public class DirectConnection {
//    private final Station from;
//    private final Station to;
//    private final String lineName;             // e.g., "Linha do Minho"
//    private final List<TrackSegment> segments; // ordered
//
//    public DirectConnection(Station from, Station to, String lineName, List<TrackSegment> segments) {
//        this.from = Objects.requireNonNull(from, "from");
//        this.to = Objects.requireNonNull(to, "to");
//        if (lineName == null || lineName.isBlank()) throw new IllegalArgumentException("lineName");
//        if (segments == null || segments.isEmpty()) throw new IllegalArgumentException("segments must not be empty");
//        this.lineName = lineName.trim();
//        this.segments = List.copyOf(new ArrayList<>(segments));
//    }
//
//    public final Station from() { return from; }
//    public final Station to() { return to; }
//    public final String lineName() { return lineName; }
//    public final List<TrackSegment> segments() { return segments; }
//
//    /** True if this connection links the two stations in either direction. */
//    public final boolean matches(Station a, Station b) {
//        return (from.equals(a) && to.equals(b)) || (from.equals(b) && to.equals(a));
//    }
//
//    @Override public final String toString() {
//        return lineName + ": " + from.name() + " → " + to.name();
//    }
//}
