package transport.app;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import transport.calc.ConflictResolutionResult;
import transport.calc.TrafficSimulator;
import transport.calc.FullTimetable;
import transport.calc.TimetableService;
import transport.calc.TrainStartRequest;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Train;

/**
 * High-level application service used by the UI layer.
 *
 * This class is the single entry point from JavaFX into the domain:
 * - hides MemoryDb and calc classes
 * - exposes only use-cases needed by the UI
 */
public class SchedulingAppService {

    private final MemoryDb db;
    private final TimetableService timetableService;
    private final TrafficSimulator trafficSimulator;

    public SchedulingAppService(MemoryDb db,
                                TimetableService timetableService,
                                TrafficSimulator trafficSimulator) {
        if (db == null) {
            throw new IllegalArgumentException("db must not be null");
        }
        if (timetableService == null) {
            throw new IllegalArgumentException("timetableService must not be null");
        }
        if (trafficSimulator == null) {
            throw new IllegalArgumentException("trafficSimulator must not be null");
        }
        this.db = db;
        this.timetableService = timetableService;
        this.trafficSimulator = trafficSimulator;
    }

    /**
     * Returns all trains known in the system.
     * UI uses this to populate lists/combo boxes.
     */
    public List<Train> listAllTrains() {
        // assumes you add MemoryDb.findAllTrains() similar to findAllSidings()
        return new ArrayList<Train>(db.findAllTrains());
    }

    /**
     * Builds a full timetable (segments + stations) for a single train.
     */
    public FullTimetable buildTimetable(long trainId,
                                        LocalDateTime startDepartureTime) {
        return timetableService.buildTimetableForTrain(trainId, startDepartureTime);
    }

    /**
     * Runs the full traffic simulation for a list of train start requests.
     * Returns conflicts + decisions + final timetables.
     */
    public ConflictResolutionResult simulateTraffic(List<TrainStartRequest> requests) {
        return trafficSimulator.simulate(requests);
    }
}