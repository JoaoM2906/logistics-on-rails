package transport.app.trainassignment;

import transport.app.SchedulingAppService;
import transport.domain.infrastructure.Station;
import transport.domain.operations.Route;
import transport.domain.operations.RouteStop;
import transport.domain.operations.Train;
import transport.domain.operations.TrainStatus;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Service for assigning trains to a route (USLP09)
 */
public class TrainAssignmentService {

    private final List<Train> allTrains;
    private final SchedulingAppService appService;

    public TrainAssignmentService(List<Train> allTrains, SchedulingAppService appService) {
        this.allTrains = allTrains;
        this.appService = appService;
    }

    public TrainAssignmentResult assignTrain(Route route) {

        List<String> trainsInTransit = new ArrayList<>();
        List<String> trainsParked = new ArrayList<>();
        List<String> trainsWaiting = new ArrayList<>();

        // get route stops to determine start and end stations
        List<RouteStop> stops = appService.listRouteStopsByRouteId(route.getId());
        Station routeStart = null;
        Station routeEnd = null;
        if (stops != null && !stops.isEmpty()) {
            routeStart = stops.get(0).getStation();
            routeEnd = stops.get(stops.size() - 1).getStation();
        }

        // collect parked trains with distance
        List<ParkedTrainInfo> parkedInfos = new ArrayList<>();

        // Get the set of last assigned train ids (if any)
        java.util.Set<Long> lastAssigned = appService.getLastAssignedTrainIds();
        // Also get the set of trains that were visible in the last Route Planner plan (USLP08)
        java.util.Set<Long> plannedFreightTrains = appService.getLastPlannedFreightTrainIds();

        // Only show trains that were part of the last Route Planner plan (USLP08) or were recently assigned.
        java.util.Set<Long> relevantIds = new java.util.HashSet<>();
        relevantIds.addAll(lastAssigned);
        relevantIds.addAll(plannedFreightTrains);

        for (Train t : allTrains) {
            if (!relevantIds.contains(t.getId())) {
                continue; // skip unrelated trains
            }

            boolean addedAsInTransit = false;

            // In-transit: the train currently has the selected route
            if (t.getRoute() != null && t.getRoute().getId() == route.getId()) {
                String destName = routeEnd != null ? routeEnd.getName() : "unknown";
                trainsInTransit.add(
                        "Train " + t.getId() + " (route: " + t.getRoute().getName() + ") - destination: " + destName
                );
                addedAsInTransit = true;
            }

            // Defensive: include trains that were just assigned in USLP08 even if the train object
            // hasn't had the route link updated yet.
            if (!addedAsInTransit && lastAssigned.contains(t.getId())) {
                String destName = routeEnd != null ? routeEnd.getName() : "unknown";
                trainsInTransit.add(
                        "Train " + t.getId() + " (route: " + route.getName() + ") - destination: " + destName
                );
                addedAsInTransit = true;
            }

            // Not in transit -> show as parked/available (include waiting as parked with annotation)
            if (!addedAsInTransit) {
                if (t.getStatus() == TrainStatus.WAITING) {
                    trainsParked.add("Train " + t.getId() + " (waiting)");
                } else {
                    Station parked = t.getCurrentStation();
                    double distanceKm = -1.0;
                    String stationName = "unknown";
                    if (parked != null && routeStart != null) {
                        stationName = parked.getName();
                        distanceKm = haversine(routeStart.getLatitude(), routeStart.getLongitude(), parked.getLatitude(), parked.getLongitude());
                    } else if (parked != null) {
                        stationName = parked.getName();
                    }
                    parkedInfos.add(new ParkedTrainInfo(t.getId(), stationName, distanceKm));
                }
            }
        }

        // sort parked trains by distance descending (unknown distances last)
        parkedInfos.sort(Comparator.comparingDouble(ParkedTrainInfo::getDistanceKm).reversed());

        for (ParkedTrainInfo p : parkedInfos) {
            String label = "Train " + p.getTrainId() + " (parked at " + p.getStationName() + ")";
            if (p.getDistanceKm() >= 0) {
                label += String.format(" - %.1f km", p.getDistanceKm());
            }
            trainsParked.add(label);
        }

        return new TrainAssignmentResult(
                route.getName(),
                trainsInTransit,
                trainsParked,
                trainsWaiting
        );
    }

    private static double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of the earth in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private static class ParkedTrainInfo {
        private final long trainId;
        private final String stationName;
        private final double distanceKm;

        public ParkedTrainInfo(long trainId, String stationName, double distanceKm) {
            this.trainId = trainId;
            this.stationName = stationName;
            this.distanceKm = distanceKm;
        }

        public long getTrainId() {
            return trainId;
        }

        public String getStationName() {
            return stationName;
        }

        public double getDistanceKm() {
            return distanceKm;
        }
    }
}
