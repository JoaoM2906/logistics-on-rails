package transport.app;

import java.util.List;

import transport.calc.ConflictResolutionResult;
import transport.calc.TimetableService;
import transport.calc.TrafficSimulator;
import transport.calc.TrainStartRequest;
import transport.domain.memory.MemoryDb;
import transport.domain.operations.Train;

/**
 * Application service facade for the UI layer.
 *
 * Responsibilities:
 * - Provide read-only access to basic domain data (trains, routes, etc.)
 * - Expose high-level operations (run simulation, get last result, ...)
 * - Hide MemoryDb, TrafficSimulator and TimetableService details from the UI.
 */
public class SchedulingAppService {

    private final MemoryDb db;
    private final TimetableService timetableService;
    private final TrafficSimulator trafficSimulator;

    private ConflictResolutionResult lastSimulationResult;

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

    // -------------------------------------------------------------------------
    // Read-only accessors used by the UI
    // -------------------------------------------------------------------------

    /** Returns all trains from the in-memory database. */
    public List<Train> listAllTrains() {
        return db.findAllTrains();
    }

    /** Alias if quiseres usar outro nome noutros sítios. */
    public List<Train> getAllTrains() {
        return listAllTrains();
    }

    public Train findTrainById(long trainId) {
        return db.findTrainById(trainId);
    }

    public MemoryDb getDb() {
        return db;
    }

    // -------------------------------------------------------------------------
    // Simulation operations
    // -------------------------------------------------------------------------

    /**
     * Runs the traffic simulation for the given list of train start requests.
     *
     * Used by SimulationView (simulateTraffic) and, mais tarde, por TrainDispatchView.
     */
    public ConflictResolutionResult simulateTraffic(List<TrainStartRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new IllegalArgumentException("requests must not be null or empty");
        }
        ConflictResolutionResult result = trafficSimulator.simulate(requests);
        this.lastSimulationResult = result;
        return result;
    }

    /** Optional: direct access to the last result (for dashboard KPIs, etc.). */
    public ConflictResolutionResult getLastSimulationResult() {
        return lastSimulationResult;
    }
}
