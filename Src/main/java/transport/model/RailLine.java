package transport.model;

public class RailLine {

    private final String id;
    private final String name;
    private final String originStationId;
    private final String destinationStationId;
    private final String ownerCompanyId;
    private final String gaugeId;

    public RailLine(String id,
                    String name,
                    String originStationId,
                    String destinationStationId,
                    String ownerCompanyId,
                    String gaugeId) {

        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Rail line id is required");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Rail line name is required");

        if (originStationId == null || originStationId.isBlank())
            throw new IllegalArgumentException("Origin station id is required");

        if (destinationStationId == null || destinationStationId.isBlank())
            throw new IllegalArgumentException("Destination station id is required");

        if (ownerCompanyId == null || ownerCompanyId.isBlank())
            throw new IllegalArgumentException("Owner company id is required");

        if (gaugeId == null || gaugeId.isBlank())
            throw new IllegalArgumentException("Gauge id is required");

        this.id = id;
        this.name = name;
        this.originStationId = originStationId;
        this.destinationStationId = destinationStationId;
        this.ownerCompanyId = ownerCompanyId;
        this.gaugeId = gaugeId;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String originStationId() {
        return originStationId;
    }

    public String destinationStationId() {
        return destinationStationId;
    }
    public String ownerCompanyId() {
        return ownerCompanyId;
    }

    public String gaugeId() {
        return gaugeId;
    }

    @Override
    public String toString() {
        return "RailLine " + name +
                " [" + id + "] (" +
                originStationId + " → " + destinationStationId + ")" +
                ", owner=" + ownerCompanyId +
                ", gauge=" + gaugeId;
    }
}
