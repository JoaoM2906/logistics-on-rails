//package transport.calc;
//
//import transport.model.Locomotive;
//import warehouse.Domain.Station;
//
//import java.util.List;
//
///** Full result for the trip: ordered sections and totals. */
//public  class TravelPlanResult {
//    private final Station from;
//    private final Station to;
//    private final Locomotive locomotive;
//    private final List<TripSectionResult> sections;
//    private final double totalMinutes;
//    private final double totalKm;
//
//    public TravelPlanResult(Station from, Station to, Locomotive locomotive,
//                            List<TripSectionResult> sections, double totalMinutes, double totalKm) {
//        this.from = from;
//        this.to = to;
//        this.locomotive = locomotive;
//        this.sections = List.copyOf(sections);
//        this.totalMinutes = totalMinutes;
//        this.totalKm = totalKm;
//    }
//
//    public final Station from() { return from; }
//    public final Station to() { return to; }
//    public final Locomotive locomotive() { return locomotive; }
//    public final List<TripSectionResult> sections() { return sections; }
//    public final double totalMinutes() { return totalMinutes; }
//    public final double totalKm() { return totalKm; }
//}
