package transport.ui.views;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ListCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;
import transport.app.SchedulingAppService;
import transport.calc.ConflictResolutionResult;
import transport.calc.FullTimetable;
import transport.calc.SegmentConflict;
import transport.calc.SegmentTimetableEntry;
import transport.calc.StationTimetableEntry;
import transport.calc.TrainStartRequest;
import transport.domain.operations.Route;
import transport.domain.operations.Train;

/**
 * Traffic Simulation screen with a modern, consistent UI:
 * - Dark theme matching MainMenu/Dashboard
 * - Nice ComboBoxes for trains (no more Train@123abc)
 * - Simple form to pick 2 trains + departure times
 * - Text area showing the simulation result
 */
public class SimulationView extends BorderPane {

    private static final DateTimeFormatter UI_FMT =
        DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    private final SchedulingAppService appService;

    private ComboBox<Train> train1Combo;
    private ComboBox<Train> train2Combo;
    private TextField start1Field;
    private TextField start2Field;
    private TextArea outputArea;

    public SimulationView(SchedulingAppService appService) {
        this.appService = appService;

        // background consistente com o resto da app
        setPadding(new Insets(24));
        setStyle("-fx-background-color: linear-gradient(to bottom right, #020617, #0b1120);");

        setCenter(buildMainContent());
        loadTrains();
    }

    public Parent getRoot() {
        return this;
    }

    // -------------------------------------------------------------------------
    // UI building
    // -------------------------------------------------------------------------

    private VBox buildMainContent() {
        VBox root = new VBox(16);
        root.setFillWidth(true);

        // --- Header ---
        Label title = new Label("Traffic Simulation");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        Label subtitle = new Label(
            "Select two freight services and their planned departure times, then run the scheduler.\n"
                + "Input format: dd-MMM-yyyy HH:mm  (e.g. 2025-11-21T08:00)\n"
                + "Results are shown as dd-MMM-yyyy HH:mm (e.g. 21-Nov-2025 08:00).");
        subtitle.setTextFill(Color.web("#9ca3af"));
        subtitle.setFont(Font.font("System", 13));

        VBox headerBox = new VBox(4, title, subtitle);
        headerBox.setPadding(new Insets(0, 0, 8, 0));

        // --- Card container ---
        VBox card = new VBox(18);
        card.setPadding(new Insets(18));
        card.setStyle(
            "-fx-background-color: rgba(15,23,42,0.95);"
                + "-fx-background-radius: 18;"
                + "-fx-border-radius: 18;"
                + "-fx-border-color: rgba(148,163,184,0.5);"
                + "-fx-border-width: 1;"
        );

        // FORM
        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(4, 0, 8, 0));

        Label trainALabel = createFormLabel("Train A");
        train1Combo = new ComboBox<>();
        styleComboBox(train1Combo);

        Label startALabel = createFormLabel("Departure A");
        start1Field = new TextField("2025-11-21T08:00");
        styleTextField(start1Field);

        Label trainBLabel = createFormLabel("Train B");
        train2Combo = new ComboBox<>();
        styleComboBox(train2Combo);

        Label startBLabel = createFormLabel("Departure B");
        start2Field = new TextField("2025-11-21T09:04");
        styleTextField(start2Field);

        // layout no grid
        form.add(trainALabel, 0, 0);
        form.add(train1Combo, 1, 0);
        form.add(startALabel, 2, 0);
        form.add(start1Field, 3, 0);

        form.add(trainBLabel, 0, 1);
        form.add(train2Combo, 1, 1);
        form.add(startBLabel, 2, 1);
        form.add(start2Field, 3, 1);

        // make some columns grow
        GridPane.setHgrow(train1Combo, Priority.ALWAYS);
        GridPane.setHgrow(train2Combo, Priority.ALWAYS);
        GridPane.setHgrow(start1Field, Priority.SOMETIMES);
        GridPane.setHgrow(start2Field, Priority.SOMETIMES);

        // Buttons row
        Button runButton = createBeigeButton("Run Simulation");
        runButton.setOnAction(e -> runSimulation());

        Button clearButton = createGhostButton("Clear Output");
        clearButton.setOnAction(e -> outputArea.clear());

        HBox buttonRow = new HBox(10, runButton, clearButton);
        buttonRow.setAlignment(Pos.CENTER_LEFT);
        buttonRow.setPadding(new Insets(4, 0, 4, 0));

        // Output area
        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setWrapText(false);
        outputArea.setStyle(
            "-fx-font-family: 'Consolas', 'monospaced';"
                + "-fx-font-size: 12px;"
                + "-fx-control-inner-background: #020617;"
                + "-fx-text-fill: #e5e7eb;"
                + "-fx-highlight-fill: #f5e6d3;"
        );

        ScrollPane scroll = new ScrollPane(outputArea);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        // small separator
        Region sep = new Region();
        sep.setPrefHeight(6);

        card.getChildren().addAll(form, buttonRow, sep, scroll);
        VBox.setVgrow(card, Priority.ALWAYS);

        root.getChildren().addAll(headerBox, card);
        VBox.setVgrow(root, Priority.ALWAYS);
        return root;
    }

    private Label createFormLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#e5e7eb"));
        l.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        return l;
    }

    private void styleTextField(TextField field) {
        field.setStyle(
            "-fx-background-color: rgba(15,23,42,0.9);"
                + "-fx-text-fill: #e5e7eb;"
                + "-fx-background-radius: 10;"
                + "-fx-border-radius: 10;"
                + "-fx-border-color: rgba(148,163,184,0.7);"
                + "-fx-border-width: 1;"
                + "-fx-prompt-text-fill: #6b7280;"
        );
    }

    private void styleComboBox(ComboBox<Train> combo) {
        combo.setStyle(
            "-fx-background-color: rgba(15,23,42,0.9);"
                + "-fx-text-fill: #e5e7eb;"
                + "-fx-background-radius: 10;"
                + "-fx-border-radius: 10;"
                + "-fx-border-color: rgba(148,163,184,0.7);"
                + "-fx-border-width: 1;"
        );

        // Converter bonito: Train 5421 · Route Name · Operator
        combo.setConverter(new StringConverter<Train>() {
            @Override
            public String toString(Train train) {
                if (train == null) {
                    return "";
                }
                String id = String.valueOf(train.getId());
                Route route = train.getRoute();
                String routeName = (route != null && route.getName() != null)
                    ? route.getName()
                    : "No route";

                String opName = "?";
                if (train.getOperator() != null) {
                    if (train.getOperator().getShortName() != null) {
                        opName = train.getOperator().getShortName();
                    } else if (train.getOperator().getName() != null) {
                        opName = train.getOperator().getName();
                    }
                }

                return "Train " + id + " · " + routeName + " · " + opName;
            }

            @Override
            public Train fromString(String string) {
                // Not needed (we always select from dropdown)
                return null;
            }
        });

        // Cell factory para lista e botão usarem o mesmo texto
        combo.setCellFactory(cb -> new ListCell<Train>() {
            @Override
            protected void updateItem(Train item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(combo.getConverter().toString(item));
                }
            }
        });

        combo.setButtonCell(new ListCell<Train>() {
            @Override
            protected void updateItem(Train item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(combo.getConverter().toString(item));
                }
            }
        });
    }

    // Estilo beige consistente com MainMenu
    private Button createBeigeButton(String text) {
        Button btn = new Button(text);
        btn.setPrefHeight(40);

        String baseStyle =
            "-fx-background-color: rgba(245, 230, 211, 0.10);"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: rgba(224, 201, 166, 0.8);"
                + "-fx-border-width: 1;"
                + "-fx-text-fill: #f9fafb;"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 8 18 8 18;";

        String hoverStyle =
            "-fx-background-color: rgba(245, 230, 211, 0.20);"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: rgba(224, 201, 166, 1.0);"
                + "-fx-border-width: 1;"
                + "-fx-text-fill: #f9fafb;"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-padding: 8 18 8 18;"
                + "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));

        return btn;
    }

    private Button createGhostButton(String text) {
        Button btn = new Button(text);
        btn.setPrefHeight(40);

        String baseStyle =
            "-fx-background-color: transparent;"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: rgba(148,163,184,0.7);"
                + "-fx-border-width: 1;"
                + "-fx-text-fill: #e5e7eb;"
                + "-fx-font-size: 13px;"
                + "-fx-padding: 8 16 8 16;";

        String hoverStyle =
            "-fx-background-color: rgba(15,23,42,0.9);"
                + "-fx-background-radius: 12;"
                + "-fx-border-radius: 12;"
                + "-fx-border-color: rgba(148,163,184,1.0);"
                + "-fx-border-width: 1;"
                + "-fx-text-fill: #f9fafb;"
                + "-fx-font-size: 13px;"
                + "-fx-padding: 8 16 8 16;"
                + "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));

        return btn;
    }

    // -------------------------------------------------------------------------
    // Data loading + simulation logic
    // -------------------------------------------------------------------------

    private void loadTrains() {
        List<Train> trains = appService.listAllTrains();
        train1Combo.setItems(FXCollections.observableArrayList(trains));
        train2Combo.setItems(FXCollections.observableArrayList(trains));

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
            outputArea.setText(
                "Invalid date/time format. Use: yyyy-MM-ddTHH:mm (e.g. 2025-11-21T08:00)");
            return;
        }

        List<TrainStartRequest> requests = new ArrayList<>();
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
        sb.append("Train ").append(t1.getId())
            .append(" starts at ").append(dt1.format(UI_FMT)).append("\n");
        sb.append("Train ").append(t2.getId())
            .append(" starts at ").append(dt2.format(UI_FMT)).append("\n\n");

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
                    .append(" | window ")
                    .append(c.getConflictStart().format(UI_FMT))
                    .append(" -> ")
                    .append(c.getConflictEnd().format(UI_FMT))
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
                    .append(" | dep=")
                    .append(se.getDepartureTime() != null
                        ? se.getDepartureTime().format(UI_FMT)
                        : "-")
                    .append(" | arr=")
                    .append(se.getArrivalTime() != null
                        ? se.getArrivalTime().format(UI_FMT)
                        : "-")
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
                    .append(st.getArrivalTime() != null
                        ? st.getArrivalTime().format(UI_FMT)
                        : "-")
                    .append(" | dep=")
                    .append(st.getDepartureTime() != null
                        ? st.getDepartureTime().format(UI_FMT)
                        : "-")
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
