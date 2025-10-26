package warehouse.transport.calc;

import warehouse.transport.model.Locomotive;
import warehouse.transport.model.Station;

import java.util.Collections;
import java.util.List;

/** Full result for the trip: ordered sections and totals. */
public  class TravelPlanResult {
    private final Station from;
    private final Station to;
    private final Locomotive locomotive;
    private final List<TripSectionResult> sections;
    private final double totalMinutes;
    private final double totalKm;

    public TravelPlanResult(Station from, Station to, Locomotive locomotive,
                            List<TripSectionResult> sections, double totalMinutes, double totalKm) {
        this.from = from;
        this.to = to;
        this.locomotive = locomotive;
        this.sections = List.copyOf(sections);
        this.totalMinutes = totalMinutes;
        this.totalKm = totalKm;
    }

    public Station from() { return from; }
    public Station to() { return to; }
    public Locomotive locomotive() { return locomotive; }
    public List<TripSectionResult> sections() { return Collections.unmodifiableList(sections); }
    public double totalMinutes() { return totalMinutes; }
    public double totalKm() { return totalKm; }
}
