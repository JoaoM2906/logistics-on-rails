package warehouse.planning.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PickingPlan {
    private final List<TrolleyBatch> trolleys;

    public PickingPlan(List<TrolleyBatch> trolleys) {
        this.trolleys = new ArrayList<>(trolleys);
    }

    public List<TrolleyBatch> getTrolleys() {
        return Collections.unmodifiableList(trolleys);
    }

    public int getTrolleyCount() {
        return trolleys.size();
    }
}
