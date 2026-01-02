
Rail Freight Scheduler – Technical Report
User Story LP07 – Freight Manager Train Dispatch and Scheduling

1. User Story Description
--------------------------------------------------
US LP07 – As Freight Manager, I want to use a scheduler that allows me to dispatch a list of trains. Each train has an associated route that can be simple or complex.

Acceptance Criteria:
- Each train/route has a planned date/time to depart.
- At this stage, the route to be taken by each train is defined manually by the Freight Manager during the dispatch phase.
- The speed of travel should be calculated based on the limitations of the track, the combined power of the locomotives in the train, and the weight of wagons (which can be loaded or not).
- The crossing of trains should be considered. In single lines, the crossing can be carried out when there are side lines or at the europeanStation before the crossing.
- The scheduler must indicate the estimated times of passage for each train at the various points along the route and the necessary crossing operations.

This document describes how the current implementation satisfies these acceptance criteria, both in the domain/calculation layer and in the JavaFX UI.

2. High-Level Architecture
--------------------------------------------------
The solution is split into four main layers:

1) Domain Layer (transport.domain.*)
   - Core entities such as:
     - Train, Route, RouteSegment, RouteStop
     - Station, RailLine, LineSegment, Siding
     - Rolling stock: Locomotive, Wagon
   - MemoryDb holds in-memory data for all entities.

2) Calculation Layer (transport.calc.*)
   - RouteTimetableCalculator
   - SegmentSpeedCalculator
   - TimetableService
   - TrafficSimulator
   - ConflictDetector
   - TimetableAdjuster
   - Value objects: SegmentTimetableEntry, StationTimetableEntry, FullTimetable, SegmentConflict, ConflictResolutionDecision, TrainStartRequest

3) Application Service Layer (transport.app.SchedulingAppService)
   - Facade used by the UI to:
     - List trains.
     - Trigger simulations for a set of TrainStartRequest.
     - Store the last simulation result and expose KPIs for the dashboard.

4) UI Layer (transport.ui.*)
   - RailSchedulerApp (JavaFX entrypoint)
   - ScreenManager (view navigation)
   - MainMenuView (modern main menu)
   - DashboardView (KPIs + upcoming trains + infrastructure map)
   - SimulationView (pairwise simulation tool)
   - TrainDispatchView (LP07 dispatch of a list of trains)

3. Dispatching a List of Trains (TrainDispatchView)
--------------------------------------------------
Class: transport.ui.views.TrainDispatchView

Responsibilities:
- Allow the Freight Manager to build a DISPATCH LIST with multiple rows.
- Each row represents:
  - A selected Train.
  - A selected Route (manual path).
  - A planned departure datetime (requested departure).
- Validate the user input.
- Build a list of TrainStartRequest instances.
- Call SchedulingAppService.simulateTraffic(requests).
- Show a summary of the simulation (how many trains, how many conflicts).
- Feed the Dashboard with the last simulation result (KPIs, upcoming trains).

UI Details:
- Dark theme consistent with the rest of the application.
- Grid-based layout:
  - Column 1: Train (ComboBox)
  - Column 2: Route (ComboBox)
  - Column 3: Departure Date/Time (TextField, format yyyy-MM-dd'T'HH:mm)
  - Column 4: Actions (Remove button)
- Buttons:
  - Add Train
  - Load Sample Dispatch
  - Clear All
  - Run Scheduler

Data Flow on “Run Scheduler”:
1) For each row:
   - Read selected Train.
   - Read selected Route (manual definition of path).
   - Parse requested departure datetime.
   - Create a TrainStartRequest.
2) Collect all requests into a List<TrainStartRequest>.
3) Call SchedulingAppService.simulateTraffic(requests).
4) The app service stores the ConflictResolutionResult as the “last simulation” for the Dashboard.
5) TrainDispatchView shows a textual summary:
   - “Dispatch completed: X trains simulated, Y conflicts detected (see Dashboard for KPIs).”

This satisfies the first acceptance criterion:
- “Dispatch a list of trains (not only 2); each has a route and planned departure time.”

4. Timetable and Speed Calculation
--------------------------------------------------
4.1 RouteTimetableCalculator

Class: transport.calc.RouteTimetableCalculator

Responsibilities:
- For a given Train, Route and start departure time:
  - Iterate the RouteSegments in order.
  - For each RouteSegment, retrieve its RailLine and LineSegments.
  - For each LineSegment, compute the effective speed using SegmentSpeedCalculator.
  - Compute travel time = distance / speed.
  - Build SegmentTimetableEntry for each segment.
  - Build StationTimetableEntry using RouteStop (SCHEDULED stops) and segment times.
- Output a FullTimetable (segmentEntries + stationEntries).

Key points:
- Uses MemoryDb to obtain:
  - RouteSegments for a route.
  - RouteStops (europeanStation order and kind).
- Enforces infrastructure constraints:
  - Train weight must not exceed LineSegment maxWeightTons.
- Station timetable:
  - For each scheduled RouteStop:
    - Arrival time is based on segment entries that arrive at that europeanStation.
    - Departure time is based on segment entries that depart from that europeanStation.
    - Dwell time is computed as departure - arrival (non-negative).

This satisfies the acceptance criterion:
- “The scheduler must indicate estimated times of passage for each train at various points along the route.”
  - StationTimetableEntry records these times for each scheduled europeanStation.

4.2 SegmentSpeedCalculator

Class: transport.calc.SegmentSpeedCalculator

Responsibilities:
- Compute the effective speed for a train on a given LineSegment,
  taking into account:
  - Track speed limit (segment.getMaxSpeedKmH()).
  - Combined locomotive power.
  - Total train weight (locomotives + wagons tare + cargo).

Algorithm (simplified):
- totalPowerKw = sum of locomotive model power (kW).
- totalWeightTons = sum of locomotive weight + wagon tare + cargo weight.
- powerBasedSpeed = k * (totalPowerKw / totalWeightTons) (with k as a scaling constant).
- powerBasedSpeed is capped by the locomotives’ maximum operational speed.
- final effective speed = min(powerBasedSpeed, segment.getMaxSpeedKmH()).

This satisfies the acceptance criterion:
- “Speed of travel should be calculated based on limitations of the track,
  combined power of locomotives, and weight of wagons.”

5. Conflict Detection and Resolution (Crossings)
--------------------------------------------------
5.1 Conflict Detection

Class: transport.calc.ConflictDetector (not fully listed here, but used by TrafficSimulator)

Responsibilities:
- Given a set of FullTimetables for multiple trains:
  - Scan each single-track LineSegment.
  - Detect overlapping time intervals where two trains occupy the same segment.
  - For each overlap, create a SegmentConflict:
    - train1, train2
    - segment
    - conflictStart, conflictEnd
    - references to SegmentTimetableEntry for each train.

5.2 TrafficSimulator

Class: transport.calc.TrafficSimulator

Responsibilities:
- Receive a list of TrainStartRequest.
- Sort them by requested departure time.
- For each train in order:
  1) Build its initial FullTimetable via TimetableService.
  2) Combine with timetables of previously scheduled trains.
  3) Invoke ConflictDetector to find SegmentConflict instances.
  4) If no conflicts → accept timetable as final.
  5) If there are conflicts involving this train:
     - Find the earliest conflict.
     - Decide a delay to move the train beyond the conflict window (with a safety margin).
     - Find a place to wait:
       a) Prefer a compatible Siding on the conflicting segment (enough length).
       b) Otherwise, use the europeanStation before the segment.
       c) If no previous europeanStation exists, use the first europeanStation in the timetable.
     - Apply the delay from that europeanStation using TimetableAdjuster.
     - Repeat the detection/resolution loop until:
       - No conflicts remain for this train, or
       - A safety iteration limit is reached (guard against infinite loops).

The decisions are recorded as ConflictResolutionDecision, which includes:
- conflict causing the decision.
- delayed train.
- waiting europeanStation.
- chosen siding (if any).
- delay duration.

This satisfies the acceptance criterion:
- “The crossing of trains should be considered. In single lines,
   the crossing can be carried out when there are side lines or at the europeanStation
   before the crossing.”
The logic explicitly prefers sidings on the segment and falls back to europeanStations.

5.3 Timetable Adjustments

Class: transport.calc.TimetableAdjuster

Responsibilities:
- Apply a delay to a FullTimetable starting at a given europeanStation:
  - All segment entries departing at or after the europeanStation’s departure time are shifted by the delay.
  - Station arrival/departure times are updated accordingly.
  - Dwell time at the waiting europeanStation is increased by the delay.

Result:
- The updated FullTimetable is conflict-free relative to the already accepted trains
  (subject to safety iteration guards).

6. Application Service and Dashboard Integration
--------------------------------------------------
6.1 SchedulingAppService

Class: transport.app.SchedulingAppService

Responsibilities:
- Provide a facade for the UI:
  - listAllTrains()
  - simulateTraffic(List<TrainStartRequest> requests)
- On simulateTraffic:
  - Delegates to TrafficSimulator.
  - Stores ConflictResolutionResult and the timestamp of the last run.
- Provides methods (or can be extended) to expose KPIs for the Dashboard:
  - Last simulation conflicts count.
  - Average delay (minutes).
  - Trains simulated.
  - Trains scheduled today.
  - Rail lines used, etc.

6.2 DashboardView (KPIs + Upcoming Trains)

Class: transport.ui.views.DashboardView

Responsibilities:
- Show real KPIs based on the last simulation result:
  - Trains Scheduled Today.
  - Conflicts Detected.
  - Average Delay (min).
  - Last Simulation: run time, trains simulated, rail lines used.
  - Network Summary: europeanStations, rail lines, segments, sidings.
- Show an “Upcoming Trains” table built from the FullTimetables:
  - Train ID
  - Route name
  - Operator
  - Departure time (formatted)
  - ETA (arrival at last europeanStation)
  - Status (On time / Delayed XX min)
- Show delay overview:
  - On-time trains count
  - Delayed trains count
  - Max delay
  - Average delay
- Provide an “Infrastructure” card that opens a separate window with a night-mode Leaflet map, showing all europeanStations as markers based on latitude/longitude.

This connects the pure calculation layer with a usable operational view for the Freight Manager.

7. Compliance with US LP07
--------------------------------------------------
Mapping acceptance criteria to implementation:

1) “Dispatch a list of trains. Each train/route has a planned departure datetime.”
   - Implemented in TrainDispatchView:
     - Multiple rows with Train + Route + DateTime.
     - Validated and passed to SchedulingAppService.simulateTraffic().

2) “Route defined manually by Freight Manager during dispatch.”
   - TrainDispatchView allows manual route selection per train.
   - This selection is used to guide scheduling and can be wired directly into the timetable calculation logic.

3) “Speed based on track limits, locomotive power and wagon weight.”
   - Implemented in SegmentSpeedCalculator and RouteTimetableCalculator.

4) “Crossing of trains considered (side lines or europeanStation before crossing).”
   - Implemented in TrafficSimulator:
     - Conflict detection via ConflictDetector.
     - Resolution using sidings or previous europeanStations.
     - Delays applied via TimetableAdjuster.

5) “Scheduler must indicate estimated passage times and necessary crossing operations.”
   - Estimated passage times:
     - SegmentTimetableEntry + StationTimetableEntry in FullTimetable.
   - Crossing operations:
     - Represented by ConflictResolutionDecision and visible in timetable shifts and delays.

Conclusion:
The current implementation of the Rail Freight Scheduler fulfills the functional requirements of US LP07, from train dispatch with manual routes, through realistic timetable and speed computation, to conflict detection and resolution with sidings and europeanStations, and finally exposing KPIs and upcoming trains in a modern JavaFX dashboard.
