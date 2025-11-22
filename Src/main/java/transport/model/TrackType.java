package transport.model;

public class TrackType {

    private final String id;
    private final String name;
    private final int numTracks;

    public TrackType(String id, String name, int numTracks) {

        if (id == null || id.isBlank())
            throw new IllegalArgumentException("TrackType id is required");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("TrackType name is required");

        if (numTracks <= 0)
            throw new IllegalArgumentException("numTracks must be > 0");

        this.id = id;
        this.name = name;
        this.numTracks = numTracks;
    }

    public String id() { return id; }
    public String name() { return name; }
    public int numTracks() { return numTracks; }

    @Override
    public String toString() {
        return "TrackType{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", numTracks=" + numTracks +
                '}';
    }
}
