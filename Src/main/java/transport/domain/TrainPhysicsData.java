package transport.domain;

public class TrainPhysicsData {
    private double totalMassTons;
    private double totalPowerKw;
    private double maxPhysicalSpeedKmh;

    // Construtores, Getters e Setters
    public TrainPhysicsData() {}

    public double getTotalMassTons() { return totalMassTons; }
    public void setTotalMassTons(double totalMassTons) { this.totalMassTons = totalMassTons; }

    public double getTotalPowerKw() { return totalPowerKw; }
    public void setTotalPowerKw(double totalPowerKw) { this.totalPowerKw = totalPowerKw; }

    public double getMaxPhysicalSpeedKmh() { return maxPhysicalSpeedKmh; }
    public void setMaxPhysicalSpeedKmh(double maxPhysicalSpeedKmh) { this.maxPhysicalSpeedKmh = maxPhysicalSpeedKmh; }
}
