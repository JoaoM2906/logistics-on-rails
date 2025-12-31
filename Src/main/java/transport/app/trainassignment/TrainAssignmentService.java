package transport.app.trainassignment;

import transport.domain.operations.Route;
import transport.domain.operations.Train;
import transport.domain.operations.TrainStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for assigning trains to a route (USLP09)
 */
public class TrainAssignmentService {

    private final List<Train> allTrains;

    public TrainAssignmentService(List<Train> allTrains) {
        this.allTrains = allTrains;
    }

    public TrainAssignmentResult assignTrain(Route route) {

        List<String> trainsInTransit = new ArrayList<>();
        List<String> trainsParked = new ArrayList<>();

        for (Train train : allTrains) {

            // Train already associated with a route → "in transit"
            if (train.getRoute() != null) {
                trainsInTransit.add(
                        "Train " + train.getId() +
                                " (route: " + train.getRoute().getName() + ")"
                );
            }
            // Train without route → "parked / available"
            else if (train.getStatus() == TrainStatus.READY) {
                trainsParked.add(
                        "Train " + train.getId() + " (parked / available)"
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
