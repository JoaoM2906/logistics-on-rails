package transport.app.routeplanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RoutePlanStop {
    private final int seq;
    private final String stationName;
    private final List<String> loadTxt;
    private final List<String> unloadTxt;

    public RoutePlanStop(int seq, String stationName, List<String> loadTxt, List<String> unloadTxt) {
        this.seq = seq;
        this.stationName = stationName;
        this.loadTxt = (loadTxt == null) ? new ArrayList<>() : new ArrayList<>(loadTxt);
        this.unloadTxt = (unloadTxt == null) ? new ArrayList<>() : new ArrayList<>(unloadTxt);
    }

    // --- getters "originais" (os teus) ---
    public int getSeq() { return seq; }
    public String getStationName() { return stationName; }
    public List<String> getLoadTxt() { return Collections.unmodifiableList(loadTxt); }
    public List<String> getUnloadTxt() { return Collections.unmodifiableList(unloadTxt); }

    // --- ✅ getters que a UI (RoutePlannerView) está a usar ---
    public int getSequence() { return seq; }
    public List<String> getLoads() { return getLoadTxt(); }
    public List<String> getUnloads() { return getUnloadTxt(); }
}
