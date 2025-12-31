package transport.domain.operations;
import transport.domain.companies.Company;
import transport.domain.infrastructure.Station;

public class Route {

    private final long id;
    private final Company operator;
    private final String name;
    private final RouteSegment[] segments;

    public Route(long id, Company operator, String name, RouteSegment[] segments) {
        this.id = id;
        this.operator = operator;
        this.name = name;
        this.segments = segments;
    }

    public long getId() {
        return id;
    }

    public Company getOperator() {
        return operator;
    }

    public String getName() {
        return name;
    }

    public RouteSegment[] getSegments() {
        return segments;
    }

    public Station getStartStation() {

        RouteSegment first = segments[0];

        for (int i = 1; i < segments.length; i++) {
            if (segments[i].getSequence() < first.getSequence()) {
                first = segments[i];
            }
        }

        return first.getRailLine().getOrigin();
    }

    public Station getEndStation() {

        RouteSegment last = segments[0];

        for (int i = 1; i < segments.length; i++) {
            if (segments[i].getSequence() > last.getSequence()) {
                last = segments[i];
            }
        }

        return last.getRailLine().getDestination();
    }

    public Station[] getStationsSequence() {

        Station[] stations = new Station[segments.length + 1];


        RouteSegment first = segments[0];

        for (int i = 1; i < segments.length; i++) {
            if (segments[i].getSequence() < first.getSequence()) {
                first = segments[i];
            }
        }

        stations[0] = first.getRailLine().getOrigin();

        // 2️⃣ seguir os segmentos por ordem
        int index = 1;
        int currentSeq = first.getSequence();

        while (index < stations.length) {
            for (int i = 0; i < segments.length; i++) {
                if (segments[i].getSequence() == currentSeq) {
                    stations[index] = segments[i].getRailLine().getDestination();
                    currentSeq++;
                    index++;
                    break;
                }
            }
        }

        return stations;
    }


}
