package warehouse.transport.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A direct operational connection between two stations (no intermediate stops required).
 * Internally it is composed of ordered track segments with possibly different speed limits.
 */
public class DirectConnection {
    private final Station from;
    private final Station to;
    private final String lineName;             // e.g., "Linha do Minho"
    private final List<TrackSegment> segments; // ordered

    public DirectConnection(Station from, Station to, String lineName, List<TrackSegment> segments) {
        this.from = Objects.requireNonNull(from, "from");
        this.to = Objects.requireNonNull(to, "to");
        if (lineName == null || lineName.isBlank()) throw new IllegalArgumentException("lineName");
        if (segments == null || segments.isEmpty()) throw new IllegalArgumentException("segments must not be empty");
        this.lineName = lineName.trim();
        this.segments = List.copyOf(new ArrayList<>(segments));
    }

    public Station from() { return from; }
    public Station to() { return to; }
    public String lineName() { return lineName; }
    public List<TrackSegment> segments() { return Collections.unmodifiableList(segments); }

    /** True if this connection links the two stations in either direction. */
    public boolean matches(Station a, Station b) {
        return (from.equals(a) && to.equals(b)) || (from.equals(b) && to.equals(a));
    }

    @Override public String toString() {
        return lineName + ": " + from.name() + " → " + to.name();
    }
}
