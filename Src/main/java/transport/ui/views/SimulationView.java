package transport.ui.views;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import transport.app.SchedulingAppService;
import transport.calc.ConflictResolutionResult;
import transport.calc.FullTimetable;
import transport.calc.SegmentConflict;
import transport.calc.StationTimetableEntry;
import transport.calc.SegmentTimetableEntry;
import transport.calc.TrainStartRequest;
import transport.domain.operations.Route;
import transport.domain.operations.Train;

/**
 * Simple UI for running traffic simulations:
 * - choose trains + start times
 * - run TrafficSimulator via SchedulingAppService
 * - show conflicts and final timetables in a text area
 *
 * This class does only presentation and input gathering;
 * all domain logic runs in the underlying calc/domain layer.
 */
public class SimulationView extends VBox {

    private final SchedulingAppService appService;

    private ComboBox<Train> train1Combo;
    private ComboBox<Train> train2Combo;
    private TextField start1Field;
    private TextField start2Field;
    private TextArea outputArea;

    public SimulationView(SchedulingAppService appService) {
        this.appService = appService;
        buildUi();
        loadTrains();
    }

    private void buildUi() {
        setPadding(new Insets(20));
        setSpacing(16);

        Label title = new Label("Traffic Simulation");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label subtitle = new Label(
                "Select two trains and their planned departure times, then run a simulation.\n"
                        + "Format for date/time: yyyy-MM-ddTHH:mm (e.g. 2025-11-21T08:00)");
        subtitle.setStyle("-fx-text-fill: #555;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        Label train1Label = new Label("Train A:");
        train1Combo = new ComboBox<Train>();
        train1Combo.setPrefWidth(300);

        Label start1Label = new Label("Start A:");
        start1Field = new TextField("2025-11-21T08:00");

        Label train2Label = new Label("Train B:");
        train2Combo = new ComboBox<Train>();
        train2Combo.setPrefWidth(300);

        Label start2Label = new Label("Start B:");
        start2Field = new TextField("2025-11-21T09:04");

        form.add(train1Label, 0, 0);
        form.add(train1Combo, 1, 0);
        form.add(start1Label, 2, 0);
        form.add(start1Field, 3, 0);

        form.add(train2Label, 0, 1);
        form.add(train2Combo, 1, 1);
        form.add(start2Label, 2, 1);
        form.add(start2Field, 3, 1);

        Button runButton = new Button("Run Simulation");
        runButton.setOnAction(e -> runSimulation());

        HBox buttonBox = new HBox(runButton);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(false);
        outputArea.setStyle("-fx-font-family: 'monospaced';");
        VBox.setVgrow(outputArea, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(outputArea);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(title, subtitle, form, buttonBox, scroll);
    }

    private void loadTrains() {
        List<Train> trains = appService.listAllTrains();
        train1Combo.setItems(FXCollections.observableArrayList(trains));
        train2Combo.setItems(FXCollections.observableArrayList(trains));

        // opcional: selecionar defaults se houver pelo menos 2
        if (trains.size() >= 1) {
            train1Combo.getSelectionModel().select(0);
        }
        if (trains.size() >= 2) {
            train2Combo.getSelectionModel().select(1);
        }
    }

    private void runSimulation() {
        outputArea.clear();

        Train t1 = train1Combo.getValue();
        Train t2 = train2Combo.getValue();
        String s1 = start1Field.getText();
        String s2 = start2Field.getText();

        if (t1 == null || t2 == null) {
            outputArea.setText("Please select both Train A and Train B.");
            return;
        }

        LocalDateTime dt1;
        LocalDateTime dt2;
        try {
            dt1 = LocalDateTime.parse(s1);
            dt2 = LocalDateTime.parse(s2);
        } catch (DateTimeParseException ex) {
            outputArea.setText("Invalid date/time format. Use: yyyy-MM-ddTHH:mm");
            return;
        }

        List<TrainStartRequest> requests = new ArrayList<TrainStartRequest>();
        requests.add(new TrainStartRequest(t1, dt1));
        requests.add(new TrainStartRequest(t2, dt2));

        try {
            ConflictResolutionResult result = appService.simulateTraffic(requests);
            renderResult(result, t1, dt1, t2, dt2);
        } catch (Exception ex) {
            ex.printStackTrace();
            outputArea.setText("Error during simulation:\n" + ex.getMessage());
        }
    }

    private void renderResult(ConflictResolutionResult result,
                              Train t1,
                              LocalDateTime dt1,
                              Train t2,
                              LocalDateTime dt2) {

        StringBuilder sb = new StringBuilder();

        sb.append("=== TRAFFIC SIMULATION (UI) ===\n");
        sb.append("Train ").append(t1.getId()).append(" starts at ").append(dt1).append("\n");
        sb.append("Train ").append(t2.getId()).append(" starts at ").append(dt2).append("\n\n");

        // original conflicts
        sb.append("=== ORIGINAL CONFLICTS DETECTED ===\n");
        List<SegmentConflict> conflicts = result.getOriginalConflicts();
        if (conflicts.isEmpty()) {
            sb.append("No conflicts detected.\n\n");
        } else {
            int idx = 1;
            for (SegmentConflict c : conflicts) {
                sb.append("#").append(idx).append(" | trains ")
                        .append(c.getTrain1().getId()).append(" & ")
                        .append(c.getTrain2().getId())
                        .append(" | segment ").append(c.getSegment().getId())
                        .append(" | window ").append(c.getConflictStart())
                        .append(" -> ").append(c.getConflictEnd())
                        .append("\n");
                idx++;
            }
            sb.append("\n");
        }

        // decisions
        sb.append("=== RESOLUTION DECISIONS ===\n");
        if (result.getDecisions().isEmpty()) {
            sb.append("No decisions taken (no conflicts).\n\n");
        } else {
            int idx = 1;
            for (var d : result.getDecisions()) {
                sb.append("#").append(idx)
                        .append(" | train ").append(d.getDelayedTrain().getId())
                        .append(" waits at ");
                if (d.getWaitingSiding() != null) {
                    sb.append("siding on segment ")
                            .append(d.getWaitingSiding().getLineSegment().getId());
                } else if (d.getWaitingStation() != null) {
                    sb.append("station ").append(d.getWaitingStation().getName());
                } else {
                    sb.append("unknown location");
                }
                sb.append(" | delay=")
                        .append(d.getDelay().toMinutes())
                        .append(" min\n");
                idx++;
            }
            sb.append("\n");
        }

        // final timetables
        sb.append("=== FINAL TIMETABLES (CONFLICT-FREE) ===\n\n");
        for (FullTimetable ft : result.getFinalTimetables()) {
            if (ft.getSegmentEntries().isEmpty()) {
                continue;
            }
            Train train = ft.getSegmentEntries().get(0).getTrain();
            Route route = train.getRoute();

            sb.append("Train ").append(train.getId())
                    .append(" operated by ")
                    .append(train.getOperator() != null ? train.getOperator().getName() : "?")
                    .append(" on route ")
                    .append(route != null ? route.getName() : "?")
                    .append("\n");

            sb.append("--- Segment timetable ---\n");
            for (SegmentTimetableEntry se : ft.getSegmentEntries()) {
                sb.append("#").append(se.getSequenceNumber())
                        .append(" | ")
                        .append(se.getFromStation() != null ? se.getFromStation().getName() : "?")
                        .append(" -> ")
                        .append(se.getToStation() != null ? se.getToStation().getName() : "?")
                        .append(" | dep=").append(se.getDepartureTime())
                        .append(" | arr=").append(se.getArrivalTime())
                        .append(" | dist=")
                        .append(String.format("%.2f", se.getDistanceMeters() / 1000.0))
                        .append(" km | speed=")
                        .append(String.format("%.0f", se.getEffectiveSpeedKmH()))
                        .append(" km/h | travel=")
                        .append(se.getTravelTime().toMinutes())
                        .append(" min\n");
            }

            sb.append("--- Station timetable ---\n");
            for (StationTimetableEntry st : ft.getStationEntries()) {
                sb.append("#").append(st.getSequenceNumber())
                        .append(" | ")
                        .append(st.getStation() != null ? st.getStation().getName() : "?")
                        .append(" | arr=")
                        .append(st.getArrivalTime() != null ? st.getArrivalTime() : "-")
                        .append(" | dep=")
                        .append(st.getDepartureTime() != null ? st.getDepartureTime() : "-")
                        .append(" | dwell=")
                        .append(st.getDwellTime() != null ? st.getDwellTime().toMinutes() : 0)
                        .append(" min\n");
            }

            sb.append("\n");
        }

        outputArea.setText(sb.toString());
        outputArea.positionCaret(0);
    }
}