package graph.algorithms;

public class MaxFlowResult {

    private final Object sourceStid;
    private final Object targetStid;
    private final int maxFlowValue;

    public MaxFlowResult(Object sourceStid, Object targetStid, int maxFlowValue) {
        this.sourceStid = sourceStid;
        this.targetStid = targetStid;
        this.maxFlowValue = maxFlowValue;
    }

    public Object getSourceStid() {
        return sourceStid;
    }

    public Object getTargetStid() {
        return targetStid;
    }

    public int getMaxFlowValue() {
        return maxFlowValue;
    }
}
