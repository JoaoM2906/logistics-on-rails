package transport.app.trainassignment;

import transport.domain.operations.Route;
import transport.domain.operations.Train;
import transport.domain.operations.TrainStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for assigning trains to a route (USLP09) - sem Stream
 */
public class TrainAssignmentService {

    private final List<Train> allTrains;

    public TrainAssignmentService(List<Train> allTrains) {
        this.allTrains = allTrains;
    }

    public TrainAssignmentResult assignTrain(Route route) {

        List<String> trainsInTransit = new ArrayList<>();
        List<String> trainsParked = new ArrayList<>();

        for (Train t : allTrains) {
            if (t.getRoute() != null) {
                trainsInTransit.add(
                        "Train " + t.getId() + " (route: " + t.getRoute().getName() + ")"
                );
            } else if (t.getStatus() == TrainStatus.READY) {
                trainsParked.add(
                        "Train " + t.getId() + " (parked / available)"
                );
            }
        }

        return new TrainAssignmentResult(
                route.getName(),
                trainsInTransit,
                trainsParked
        );
    }
}
