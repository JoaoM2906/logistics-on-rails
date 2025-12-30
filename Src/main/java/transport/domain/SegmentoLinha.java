package transport.domain;

public class SegmentoLinha {
    private double length;   // Comprimento em metros
    private double maxSpeed; // Velocidade máxima em km/h

    // Adicione 'grade' se tiver essa info na BD
    // private double grade;

    public SegmentoLinha() {}

    public SegmentoLinha(double length, double maxSpeed) {
        this.length = length;
        this.maxSpeed = maxSpeed;
    }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }

    public double getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(double maxSpeed) { this.maxSpeed = maxSpeed; }
}