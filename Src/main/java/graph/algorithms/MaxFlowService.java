package graph.algorithms;

import graph.Graph;

/**
 * USEI14 – Maximum throughput between two hubs
 */
public class MaxFlowService {

    public static <V> MaxFlowResult execute(
            Graph<V, Integer> graph,
            V sourceStid,
            V targetStid) {

        int maxFlowValue =
                MaxFlowAlgorithm.compute(graph, sourceStid, targetStid);

        return new MaxFlowResult(
                sourceStid,
                targetStid,
                maxFlowValue
        );
    }
}
