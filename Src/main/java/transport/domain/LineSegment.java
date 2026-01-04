//package transport.domain;
//
///**
// * Represents a segment of the track (Edge in the graph).
// * Now includes Siding Length for physical validation.
// */
//public class LineSegment {
//    private int id;
//    private double length;       // Segment length in meters
//    private double maxSpeed;     // Speed limit in km/h
//    private double sidingLength; // Length of the siding/parking area (0 if none)
//
//    public LineSegment() {
//    }
//
//    public LineSegment(int id, double length, double maxSpeed, double sidingLength) {
//        this.id = id;
//        this.length = length;
//        this.maxSpeed = maxSpeed;
//        this.sidingLength = sidingLength;
//    }
//
//    public int getId() { return id; }
//    public void setId(int id) { this.id = id; }
//
//    public double getLength() { return length; }
//    public void setLength(double length) { this.length = length; }
//
//    public double getMaxSpeed() { return maxSpeed; }
//    public void setMaxSpeed(double maxSpeed) { this.maxSpeed = maxSpeed; }
//
//    /**
//     * Gets the length of the siding in meters.
//     * @return The length, or 0.0 if no siding exists.
//     */
//    public double getSidingLength() { return sidingLength; }
//    public void setSidingLength(double sidingLength) { this.sidingLength = sidingLength; }
//
//    /**
//     * Helper method to check if a siding exists.
//     * @return true if siding length is greater than 0.
//     */
//    public boolean hasSiding() {
//        return this.sidingLength > 0;
//    }
//
//    @Override
//    public String toString() {
//        return "Segment " + id + " (" + length + "m, Siding: " + sidingLength + "m)";
//    }
//}