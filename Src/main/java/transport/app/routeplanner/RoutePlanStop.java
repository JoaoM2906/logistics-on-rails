package transport.app.routeplanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One stop in the USLP08 RoutePlan.
 *
 * Each stop has a station name and two lists of actions:
 * - loads: freights to load at this station
 * - unloads: freights to unload at this station
 */
public class RoutePlanStop {

    private final int sequence;
    private final String stationName;
    private final List<String> loads;
    private final List<String> unloads;

    public RoutePlanStop(int sequence,
                         String stationName,
                         List<String> loads,
                         List<String> unloads) {

        this.sequence = sequence;
        this.stationName = stationName;

        this.loads = toUnmodifiableList(loads);
        this.unloads = toUnmodifiableList(unloads);
    }

    public int getSequence() {
        return sequence;
    }

    public String getStationName() {
        return stationName;
    }

    public List<String> getLoads() {
        return loads;
    }

    public List<String> getUnloads() {
        return unloads;
    }

    private static List<String> toUnmodifiableList(List<String> in) {
        List<String> tmp = new ArrayList<String>();
        if (in != null) {
            int i;
            for (i = 0; i < in.size(); i++) {
                tmp.add(in.get(i));
            }
        }
        return Collections.unmodifiableList(tmp);
    }
}
