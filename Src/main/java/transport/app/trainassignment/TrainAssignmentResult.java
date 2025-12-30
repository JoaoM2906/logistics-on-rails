package transport.app.trainassignment;

import java.util.List;

/**
 * DTO for the result of train assignment (USLP09)
 */
public class TrainAssignmentResult {

    private final String trainId;
    private final List<String> locomotives;
    private final List<String> carriages;

    public TrainAssignmentResult(String trainId, List<String> locomotives, List<String> carriages) {
        this.trainId = trainId;
        this.locomotives = locomotives;
        this.carriages = carriages;
    }

    public String getTrainId() {
        return trainId;
    }

    public List<String> getLocomotives() {
        return locomotives;
    }

    public List<String> getCarriages() {
        return carriages;
    }
}
