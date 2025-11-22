package transport.model;

public class Station {

    private final String id;
    private final String name;
    private final String stationTypeId;

    public Station(String id, String name, String stationTypeId) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Station id is required");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Station name is required");

        if (stationTypeId == null || stationTypeId.isBlank())
            throw new IllegalArgumentException("Station type id is required");

        this.id = id;
        this.name = name;
        this.stationTypeId = stationTypeId;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String stationTypeId() {
        return stationTypeId;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (type " + stationTypeId + ")";
    }
}
