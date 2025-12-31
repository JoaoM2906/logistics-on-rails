package transport.domain;

/**
 * Data Transfer Object (DTO) to hold train physics data retrieved from the database.
 */
public class TrainPhysicsData {
    private double totalMassTons;       // Total weight (Locomotive + Wagons + Cargo)
    private double totalPowerKw;        // Total power of locomotives
    private double maxPhysicalSpeedKmh; // Mechanical speed limit of the rolling stock

    public TrainPhysicsData() {}

    public double getTotalMassTons() { return totalMassTons; }
    public void setTotalMassTons(double totalMassTons) { this.totalMassTons = totalMassTons; }

    public double getTotalPowerKw() { return totalPowerKw; }
    public void setTotalPowerKw(double totalPowerKw) { this.totalPowerKw = totalPowerKw; }

    public double getMaxPhysicalSpeedKmh() { return maxPhysicalSpeedKmh; }
    public void setMaxPhysicalSpeedKmh(double maxPhysicalSpeedKmh) { this.maxPhysicalSpeedKmh = maxPhysicalSpeedKmh; }

    @Override
    public String toString() {
        return "TrainPhysicsData{Mass=" + totalMassTons + "t, Power=" + totalPowerKw + "kW, MaxSpeed=" + maxPhysicalSpeedKmh + "km/h}";
    }
}