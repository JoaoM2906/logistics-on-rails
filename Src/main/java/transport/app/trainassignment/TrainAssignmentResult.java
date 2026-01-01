package transport.app.trainassignment;

import java.util.List;

/**
 * DTO for listing trains available for assignment (USLP09 – step 1)
 */
public class TrainAssignmentResult {

    private final String routeName;
    private final List<String> trainsInTransit;
    private final List<String> trainsParked;
    private final List<String> trainsWaiting;

    public TrainAssignmentResult(
            String routeName,
            List<String> trainsInTransit,
            List<String> trainsParked,
            List<String> trainsWaiting
    ) {
        this.routeName = routeName;
        this.trainsInTransit = trainsInTransit;
        this.trainsParked = trainsParked;
        this.trainsWaiting = trainsWaiting;
    }

    public String getRouteName() {
        return routeName;
    }

    public List<String> getTrainsInTransit() {
        return trainsInTransit;
    }

    public List<String> getTrainsParked() {
        return trainsParked;
    }

    public List<String> getTrainsWaiting() {
        return trainsWaiting;
    }


}
