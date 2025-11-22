package transport.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Route {

    private final String id;
    private final String name;
    private final String operatorCompanyId;   // from ROUTE.operator_company_id

    private final List<ScheduledRouteStop> stops;

    public Route(String id,
                 String name,
                 String operatorCompanyId) {

        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Route id is required");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Route name is required");

        if (operatorCompanyId == null || operatorCompanyId.isBlank())
            throw new IllegalArgumentException("Operator company id is required");

        this.id = id;
        this.name = name;
        this.operatorCompanyId = operatorCompanyId;
        this.stops = new ArrayList<>();
    }

    // --------------------------------------------------
    // Getters
    // --------------------------------------------------

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String operatorCompanyId() {
        return operatorCompanyId;
    }

    public List<ScheduledRouteStop> stops() {
        return Collections.unmodifiableList(stops);
    }

    // --------------------------------------------------
    // Business Logic
    // --------------------------------------------------

    /**
     * Adds a stop to the route ensuring the sequence order is strictly increasing.
     */
    public void addStop(ScheduledRouteStop stop) {
        if (stop == null)
            throw new IllegalArgumentException("Stop cannot be null");

        if (!stops.isEmpty()) {
            ScheduledRouteStop last = stops.get(stops.size() - 1);

            if (stop.sequenceNumber() <= last.sequenceNumber()) {
                throw new IllegalArgumentException(
                        "ScheduledRouteStop sequence must be strictly increasing. " +
                                stop.sequenceNumber() + " <= " + last.sequenceNumber()
                );
            }
        }

        stops.add(stop);
    }

    /**
     * Returns the first station on the route or null if empty.
     */
    public Station origin() {
        if (stops.isEmpty()) return null;
        return stops.get(0).station();
    }

    /**
     * Returns the final station on the route or null if empty.
     */
    public Station destination() {
        if (stops.isEmpty()) return null;
        return stops.get(stops.size() - 1).station();
    }

    @Override
    public String toString() {
        return "Route " + id + " (" + name + ") operated by company " + operatorCompanyId;
    }
}
