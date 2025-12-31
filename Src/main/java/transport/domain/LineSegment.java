package transport.domain;

/**
 * Represents a segment of the track (Edge in the graph).
 */
public class LineSegment {
    private double length;   // Length in meters
    private double maxSpeed;
    private int id; // Speed limit of the track in km/h
    private boolean hasSiding;

    // Future improvement: Add 'grade' (slope) here if available in the DB
    // private double gradePercentage;

    public LineSegment() {}

    public LineSegment(double length, double maxSpeed) {
        this.length = length;
        this.maxSpeed = maxSpeed;
    }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }

    public double getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(double maxSpeed) { this.maxSpeed = maxSpeed; }

    public int getId() { return id; }

    public void setId(int id) { this.id = id;
    }

    public boolean hasSiding() { return hasSiding; }
    public void setHasSiding(boolean hasSiding) { this.hasSiding = hasSiding; }
}