package transport.domain.operations;
import transport.domain.companies.Company;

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
}

