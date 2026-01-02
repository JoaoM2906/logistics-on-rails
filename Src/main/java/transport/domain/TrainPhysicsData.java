package transport.domain;

/**
 * Simple DTO to hold physics data retrieved from the database.
 */
public class TrainPhysicsData {
    private final double totalMassTons;
    private final double totalPowerKw;
    private final double maxPhysicalSpeedKmh;

    public TrainPhysicsData(double totalMassTons, double totalPowerKw, double maxPhysicalSpeedKmh) {
        this.totalMassTons = totalMassTons;
        this.totalPowerKw = totalPowerKw;
        this.maxPhysicalSpeedKmh = maxPhysicalSpeedKmh;
    }

    public double getTotalMassTons() { return totalMassTons; }
    public double getTotalPowerKw() { return totalPowerKw; }
    public double getMaxPhysicalSpeedKmh() { return maxPhysicalSpeedKmh; }
}