//package transport.calc;
//
//import transport.model.*;
//import warehouse.Domain.Station;
//
//
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * Computes travel time for a direct connection between two stations using a selected locomotive.
// * Assumptions for USLP03: instantaneous acceleration; constant speed per segment
// * capped by the minimum of locomotive vmax and segment speed limit.
// */
//public  class TravelTimeCalculator {
//
//    /**
//     * Finds the direct connection linking the two stations (either direction) and computes the plan.
//     * @throws IllegalArgumentException if no direct connection exists between A and B.
//     */
//    public final TravelPlanResult estimateDirect(Station a, Station b, Locomotive loco,
//                                                 List<DirectConnection> connections) {
//        if (a == null || b == null) throw new IllegalArgumentException("stations cannot be null");
//        if (loco == null) throw new IllegalArgumentException("locomotive cannot be null");
//        if (connections == null || connections.isEmpty()) {
//            throw new IllegalArgumentException("no connections available");
//        }
//
//        DirectConnection match = connections.stream()
//                .filter(c -> c.matches(a, b))
//                .findFirst()
//                .orElseThrow(() -> new IllegalArgumentException(
//                        "No direct connection between " + a.name() + " and " + b.name()));
//
//        // If requested direction is reversed, we still list segments in physical order.
//        // For reporting, we respect the requested A -> B direction in the header.
//        List<TripSectionResult> results = new ArrayList<>();
//        double totalMin = 0.0;
//        double totalKm  = 0.0;
//
//        for (TrackSegment seg : match.segments()) {
//            double v = Math.min(loco.maxSpeedKph(), seg.speedLimitKph());
//            // t (min) = distance (km) / speed (km/h) * 60
//            double minutes = (seg.lengthKm() / v) * 60.0;
//            totalMin += minutes;
//            totalKm  += seg.lengthKm();
//            results.add(new TripSectionResult(seg, v, minutes));
//        }
//
//        return new TravelPlanResult(a, b, loco, results, totalMin, totalKm);
//    }
//}
