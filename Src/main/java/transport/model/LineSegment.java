package transport.model;

public class LineSegment {

    private final String id;
    private final RailLine railLineId;
    private final int sequenceOrder;

    private final boolean electrified;
    private final double maxWeightKgPerMeter;
    private final double lengthMeters;
    private final double maxSpeedKph;

    private final int numberOfTracks;

    // Optional siding data
    private final Integer sidingPositionMeters;
    private final Integer sidingLengthMeters;

    public LineSegment(String id,
                       RailLine railLineId,
                       int sequenceOrder,
                       boolean electrified,
                       double maxWeightKgPerMeter,
                       double lengthMeters,
                       double maxSpeedKph,
                       int numberOfTracks,
                       Integer sidingPositionMeters,
                       Integer sidingLengthMeters) {

        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Segment id is required");

        if (railLineId == null)
            throw new IllegalArgumentException("Rail line id is required");

        if (sequenceOrder < 0)
            throw new IllegalArgumentException("Invalid sequence order");

        if (maxWeightKgPerMeter <= 0)
            throw new IllegalArgumentException("Max weight must be > 0");

        if (lengthMeters <= 0)
            throw new IllegalArgumentException("Length must be > 0");

        if (maxSpeedKph <= 0)
            throw new IllegalArgumentException("Max speed must be > 0");

        if (numberOfTracks <= 0)
            throw new IllegalArgumentException("Number of tracks must be > 0");

        this.id = id;
        this.railLineId = railLineId;
        this.sequenceOrder = sequenceOrder;
        this.electrified = electrified;
        this.maxWeightKgPerMeter = maxWeightKgPerMeter;
        this.lengthMeters = lengthMeters;
        this.maxSpeedKph = maxSpeedKph;
        this.numberOfTracks = numberOfTracks;

        this.sidingPositionMeters = sidingPositionMeters;
        this.sidingLengthMeters = sidingLengthMeters;
    }

    public String id() {
        return id;
    }

    public RailLine railLine() {
        return railLineId;
    }

    public int sequenceOrder() {
        return sequenceOrder;
    }

    public boolean isElectrified() {
        return electrified;
    }

    public double maxWeightKgPerMeter() {
        return maxWeightKgPerMeter;
    }

    public double lengthMeters() {
        return lengthMeters;
    }

    public double maxSpeedKph() {
        return maxSpeedKph;
    }

    public int numberOfTracks() {
        return numberOfTracks;
    }

    public boolean isSingleTrack() {
        return numberOfTracks == 1;
    }

    public Integer sidingPositionMeters() {
        return sidingPositionMeters;
    }

    public Integer sidingLengthMeters() {
        return sidingLengthMeters;
    }

    @Override
    public String toString() {
        return "LineSegment " + id +
                " [Line=" + railLineId.id() +
                ", seq=" + sequenceOrder +
                ", length=" + lengthMeters + "m" +
                ", speed=" + maxSpeedKph + "km/h" +
                ", tracks=" + numberOfTracks +
                ", electrified=" + electrified +
                "]";
    }
}
