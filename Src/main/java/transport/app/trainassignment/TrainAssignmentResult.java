package transport.app.trainassignment;

import java.util.List;

/**
 * DTO for listing trains available for assignment (USLP09 – step 1)
 */
public class TrainAssignmentResult {

    private final String routeName;
    private final List<String> trainsInTransit;
    private final List<String> trainsParked;

    public TrainAssignmentResult(
            String routeName,
            List<String> trainsInTransit,
            List<String> trainsParked
    ) {
        this.routeName = routeName;
        this.trainsInTransit = trainsInTransit;
        this.trainsParked = trainsParked;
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


}
