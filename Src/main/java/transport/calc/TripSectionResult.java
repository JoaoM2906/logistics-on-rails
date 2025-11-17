//package transport.calc;
//
//import transport.model.TrackSegment;
//
///** Result for a single segment: speed actually used and time. */
//public  class TripSectionResult {
//    private final TrackSegment segment;
//    private final double speedUsedKph;   // min(loco vmax, segment limit)
//    private final double minutes;        // time spent on this segment
//
//    public TripSectionResult(TrackSegment segment, double speedUsedKph, double minutes) {
//        this.segment = segment;
//        this.speedUsedKph = speedUsedKph;
//        this.minutes = minutes;
//    }
//
//    public final TrackSegment segment() { return segment; }
//    public final double speedUsedKph() { return speedUsedKph; }
//    public final double minutes() { return minutes; }
//
//    @Override public final String toString() {
//        return segment.name() + " | v=" + speedUsedKph + " km/h | t=" + String.format("%.2f", minutes) + " min";
//    }
//}
