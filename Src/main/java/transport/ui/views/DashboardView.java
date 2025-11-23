package transport.ui.views;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import transport.app.SchedulingAppService;
import transport.calc.ConflictResolutionDecision;
import transport.calc.ConflictResolutionResult;
import transport.calc.FullTimetable;
import transport.calc.SegmentTimetableEntry;
import transport.calc.StationTimetableEntry;
import transport.domain.infrastructure.Station;
import transport.domain.memory.MemoryDb;
import transport.domain.infrastructure.LineSegment;
import transport.domain.infrastructure.RailLine;
import transport.domain.infrastructure.Siding;
import transport.domain.operations.Route;
import transport.domain.operations.Train;

/**
 * Main dashboard view.
 *
 * Left side:
 *   - KPIs (real data from last simulation + network summary).
 *
 * Right side:
 *   - Upcoming trains table (from last simulation result, not mocks).
 *   - Delay overview (on-time / delayed / max / avg).
 *   - Infrastructure card with interactive map.
 */
public class DashboardView {

    private static final DateTimeFormatter TABLE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm", Locale.ENGLISH);

    private final SchedulingAppService appService;
    private final MemoryDb db;
    private final BorderPane root;

    public DashboardView(SchedulingAppService appService) {
        this.appService = appService;
        this.db = MemoryDb.getInstance();
        this.root = buildUi();
    }

    public Parent getRoot() {
        return root;
    }

    // -------------------------------------------------------------------------
    // UI
    // -------------------------------------------------------------------------

    private BorderPane buildUi() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(24));
        pane.setStyle("-fx-background-color: linear-gradient(to bottom right, #020617, #0b1120);");

        // --- Top: title + subtitle ---
        VBox header = new VBox(4);
        Label title = new Label("Dashboard");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        Label subtitle = new Label("Operational overview of freight trains and infrastructure.");
        subtitle.setTextFill(Color.web("#9ca3af"));
        subtitle.setFont(Font.font("System", 14));

        header.getChildren().addAll(title, subtitle);
        pane.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 16, 0));

        // --- Center: main content layout ---
        HBox mainContent = new HBox(24);
        mainContent.setAlignment(Pos.TOP_LEFT);

        VBox leftColumn = buildKpiColumn();
        VBox rightColumn = buildRightColumn();

        HBox.setHgrow(leftColumn, Priority.NEVER);
        HBox.setHgrow(rightColumn, Priority.ALWAYS);

        mainContent.getChildren().addAll(leftColumn, rightColumn);
        pane.setCenter(mainContent);

        return pane;
    }

    // -------------------------------------------------------------------------
    // LEFT COLUMN – KPIs
    // -------------------------------------------------------------------------

    private VBox buildKpiColumn() {
        VBox column = new VBox(16);
        column.setAlignment(Pos.TOP_LEFT);
        column.setPrefWidth(260);

        Label sectionTitle = new Label("Overview");
        sectionTitle.setTextFill(Color.web("#e5e7eb"));
        sectionTitle.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));

        Region spacer = new Region();
        spacer.setPrefHeight(4);

        VBox kpiGrid = new VBox(12);

        // 1) Trains scheduled today (based on last simulation)
        int trainsToday = appService.getLastSimulationTrainsScheduledToday();
        kpiGrid.getChildren().add(createKpiCard(
                "Trains Scheduled Today",
                String.valueOf(trainsToday),
                "Number of services with departure date = today"));

        // 2) Conflicts detected (real)
        int conflicts = appService.getLastSimulationConflicts();
        kpiGrid.getChildren().add(createKpiCard(
                "Conflicts Detected",
                String.valueOf(conflicts),
                "Number of original conflicts in last simulation"));

        // 3) Average delay (min)
        long avgDelay = appService.getLastSimulationAverageDelayMinutes();
        kpiGrid.getChildren().add(createKpiCard(
                "Average Delay (min)",
                String.valueOf(avgDelay),
                "Average delay per delayed train in last simulation"));

        // 4) Last simulation summary (run time, trains, lines)
        VBox lastSimCard = createLastSimulationCard();
        kpiGrid.getChildren().add(lastSimCard);

        // 5) Network summary
        VBox networkCard = createNetworkSummaryCard();
        kpiGrid.getChildren().add(networkCard);

        column.getChildren().addAll(sectionTitle, spacer, kpiGrid);
        return column;
    }

    private VBox createKpiCard(String title, String value, String description) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: rgba(15,23,42,0.9);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.6);" +
                        "-fx-border-width: 1;"
        );

        Label titleLbl = new Label(title);
        titleLbl.setTextFill(Color.web("#9ca3af"));
        titleLbl.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));

        Label valueLbl = new Label(value);
        valueLbl.setTextFill(Color.web("#e5e7eb"));
        valueLbl.setFont(Font.font("System", FontWeight.BOLD, 20));

        Label descLbl = new Label(description);
        descLbl.setTextFill(Color.web("#6b7280"));
        descLbl.setFont(Font.font("System", 11));

        card.getChildren().addAll(titleLbl, valueLbl, descLbl);

        return card;
    }

    private VBox createLastSimulationCard() {
        VBox card = new VBox(6);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: rgba(15,23,42,0.9);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.6);" +
                        "-fx-border-width: 1;"
        );

        Label titleLbl = new Label("Last Simulation");
        titleLbl.setTextFill(Color.web("#9ca3af"));
        titleLbl.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));

        String runAt = appService.getLastSimulationRunAtFormatted();
        int trainsSimulated = appService.getLastSimulationTrainsSimulated();
        int railLinesUsed = appService.getLastSimulationRailLinesUsed();

        Label l1 = new Label("Run at: " + runAt);
        l1.setTextFill(Color.web("#e5e7eb"));
        l1.setFont(Font.font("System", 12));

        Label l2 = new Label("Trains simulated: " + trainsSimulated);
        l2.setTextFill(Color.web("#e5e7eb"));
        l2.setFont(Font.font("System", 12));

        Label l3 = new Label("Rail lines used: " + railLinesUsed);
        l3.setTextFill(Color.web("#e5e7eb"));
        l3.setFont(Font.font("System", 12));

        card.getChildren().addAll(titleLbl, l1, l2, l3);
        return card;
    }

    private VBox createNetworkSummaryCard() {
        VBox card = new VBox(6);
        card.setPadding(new Insets(14));
        card.setStyle(
                "-fx-background-color: rgba(15,23,42,0.9);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.6);" +
                        "-fx-border-width: 1;"
        );

        Label titleLbl = new Label("Network Summary");
        titleLbl.setTextFill(Color.web("#9ca3af"));
        titleLbl.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));

        int stationsCount = db.findAllStations().size();
        int railLineCount = db.findAllRailLines().size();
        int segmentCount = db.findAllLineSegments().size();
        int sidingCount = db.findAllSidings().size();

        Label l1 = new Label("Stations: " + stationsCount);
        l1.setTextFill(Color.web("#e5e7eb"));
        l1.setFont(Font.font("System", 12));

        Label l2 = new Label("Rail lines: " + railLineCount);
        l2.setTextFill(Color.web("#e5e7eb"));
        l2.setFont(Font.font("System", 12));

        Label l3 = new Label("Line segments: " + segmentCount);
        l3.setTextFill(Color.web("#e5e7eb"));
        l3.setFont(Font.font("System", 12));

        Label l4 = new Label("Sidings: " + sidingCount);
        l4.setTextFill(Color.web("#e5e7eb"));
        l4.setFont(Font.font("System", 12));

        card.getChildren().addAll(titleLbl, l1, l2, l3, l4);
        return card;
    }

    // -------------------------------------------------------------------------
    // RIGHT COLUMN – Table + delays + infra
    // -------------------------------------------------------------------------

    private VBox buildRightColumn() {
        VBox right = new VBox(20);
        right.setAlignment(Pos.TOP_LEFT);

        // Upcoming trains card
        VBox upcomingCard = new VBox(10);
        upcomingCard.setPadding(new Insets(16));
        upcomingCard.setStyle(
                "-fx-background-color: rgba(15,23,42,0.95);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.5);" +
                        "-fx-border-width: 1;"
        );

        Label upcomingTitle = new Label("Upcoming Trains (Last Simulation)");
        upcomingTitle.setTextFill(Color.web("#e5e7eb"));
        upcomingTitle.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));

        TableView<UpcomingTrainRow> table = createUpcomingTrainsTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        // small "details" hint below the table
        Label hint = new Label("Select a train in the table to see details.");
        hint.setTextFill(Color.web("#64748b"));
        hint.setFont(Font.font("System", 11));

        // delay overview
        VBox delayOverview = createDelayOverviewCard();

        upcomingCard.getChildren().addAll(upcomingTitle, table, hint, delayOverview);

        // Infrastructure card (map button)
        VBox infraCard = new VBox(10);
        infraCard.setPadding(new Insets(16));
        infraCard.setStyle(
                "-fx-background-color: rgba(15,23,42,0.95);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.5);" +
                        "-fx-border-width: 1;"
        );

        Label infraTitle = new Label("Infrastructure");
        infraTitle.setTextFill(Color.web("#e5e7eb"));
        infraTitle.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));

        Label infraDesc = new Label("Open an interactive map of the rail network stations.");
        infraDesc.setTextFill(Color.web("#9ca3af"));
        infraDesc.setFont(Font.font("System", 12));

        javafx.scene.control.Button mapButton =
                new javafx.scene.control.Button("Open Infrastructure Map");
        mapButton.setStyle(
                "-fx-background-color: rgba(245,230,211,0.10);" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-color: rgba(224,201,166,0.9);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #f9fafb;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 14 8 14;"
        );
        mapButton.setOnMouseEntered(e -> mapButton.setStyle(
                "-fx-background-color: rgba(245,230,211,0.22);" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-color: rgba(224,201,166,1.0);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #f9fafb;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 14 8 14;" +
                        "-fx-cursor: hand;"
        ));
        mapButton.setOnMouseExited(e -> mapButton.setStyle(
                "-fx-background-color: rgba(245,230,211,0.10);" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-color: rgba(224,201,166,0.9);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #f9fafb;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 8 14 8 14;"
        ));

        mapButton.setOnAction(e -> openInfrastructureMapWindow());

        infraCard.getChildren().addAll(infraTitle, infraDesc, mapButton);

        right.getChildren().addAll(upcomingCard, infraCard);
        VBox.setVgrow(upcomingCard, Priority.ALWAYS);

        return right;
    }

    private TableView<UpcomingTrainRow> createUpcomingTrainsTable() {
        TableView<UpcomingTrainRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(260);

        table.setStyle(
                "-fx-background-color: rgba(15,23,42,1.0);" +
                        "-fx-table-cell-border-color: transparent;" +
                        "-fx-text-fill: #e5e7eb;" +
                        "-fx-table-header-border-color: transparent;"
        );

        TableColumn<UpcomingTrainRow, String> trainCol = new TableColumn<>("Train");
        trainCol.setCellValueFactory(new PropertyValueFactory<>("trainId"));

        TableColumn<UpcomingTrainRow, String> routeCol = new TableColumn<>("Route");
        routeCol.setCellValueFactory(new PropertyValueFactory<>("routeName"));

        TableColumn<UpcomingTrainRow, String> operatorCol = new TableColumn<>("Operator");
        operatorCol.setCellValueFactory(new PropertyValueFactory<>("operatorName"));

        TableColumn<UpcomingTrainRow, String> departureCol = new TableColumn<>("Departure");
        departureCol.setCellValueFactory(new PropertyValueFactory<>("departureTime"));

        TableColumn<UpcomingTrainRow, String> etaCol = new TableColumn<>("ETA");
        etaCol.setCellValueFactory(new PropertyValueFactory<>("eta"));

        TableColumn<UpcomingTrainRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(trainCol, routeCol, operatorCol, departureCol, etaCol, statusCol);

        // preencher com dados REAIS da última simulação
        List<UpcomingTrainRow> rows = buildTrainRowsFromLastSimulation();
        table.getItems().addAll(rows);

        return table;
    }

    private VBox createDelayOverviewCard() {
        VBox card = new VBox(4);
        card.setPadding(new Insets(12, 8, 8, 8));
        card.setStyle(
                "-fx-background-color: rgba(15,23,42,0.9);" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-radius: 14;" +
                        "-fx-border-color: rgba(51,65,85,0.8);" +
                        "-fx-border-width: 1;"
        );

        Label title = new Label("Delays Overview");
        title.setTextFill(Color.web("#cbd5f5"));
        title.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));

        ConflictResolutionResult result = appService.getLastSimulationResult();

        int onTime = 0;
        int delayed = 0;
        long maxDelay = 0;
        long avgDelay = 0;

        if (result != null) {
            Map<Long, Long> totalDelayPerTrain = computeTotalDelayPerTrain(result);
            delayed = 0;
            onTime = 0;
            long sum = 0;
            for (FullTimetable ft : result.getFinalTimetables()) {
                if (ft.getSegmentEntries().isEmpty()) {
                    continue;
                }
                long id = ft.getSegmentEntries().get(0).getTrain().getId();
                long d = totalDelayPerTrain.getOrDefault(id, 0L);
                if (d > 0) {
                    delayed++;
                    sum += d;
                    if (d > maxDelay) {
                        maxDelay = d;
                    }
                } else {
                    onTime++;
                }
            }
            if (delayed > 0) {
                avgDelay = sum / delayed;
            }
        }

        Label l1 = new Label("On time: " + onTime);
        l1.setTextFill(Color.web("#e5e7eb"));
        l1.setFont(Font.font("System", 11));

        Label l2 = new Label("Delayed: " + delayed);
        l2.setTextFill(Color.web("#e5e7eb"));
        l2.setFont(Font.font("System", 11));

        Label l3 = new Label("Max delay: " + maxDelay + " min");
        l3.setTextFill(Color.web("#e5e7eb"));
        l3.setFont(Font.font("System", 11));

        Label l4 = new Label("Avg delay: " + avgDelay + " min");
        l4.setTextFill(Color.web("#e5e7eb"));
        l4.setFont(Font.font("System", 11));

        card.getChildren().addAll(title, l1, l2, l3, l4);
        return card;
    }

    // -------------------------------------------------------------------------
    // BUILD TRAIN ROWS FROM REAL SIMULATION RESULT
    // -------------------------------------------------------------------------

    private List<UpcomingTrainRow> buildTrainRowsFromLastSimulation() {
        List<UpcomingTrainRow> rows = new ArrayList<>();

        ConflictResolutionResult result = appService.getLastSimulationResult();
        if (result == null) {
            return rows;
        }

        Map<Long, Long> totalDelayPerTrain = computeTotalDelayPerTrain(result);

        for (FullTimetable ft : result.getFinalTimetables()) {
            List<SegmentTimetableEntry> segs = ft.getSegmentEntries();
            if (segs.isEmpty()) {
                continue;
            }

            SegmentTimetableEntry first = segs.get(0);
            SegmentTimetableEntry last = segs.get(segs.size() - 1);

            Train train = first.getTrain();
            Route route = train.getRoute();

            String trainIdStr = String.valueOf(train.getId());
            String routeName = (route != null && route.getName() != null)
                    ? route.getName()
                    : "?";

            String operatorName = "?";
            if (train.getOperator() != null) {
                if (train.getOperator().getShortName() != null) {
                    operatorName = train.getOperator().getShortName();
                } else if (train.getOperator().getName() != null) {
                    operatorName = train.getOperator().getName();
                }
            }

            LocalDateTime dep = first.getDepartureTime();
            LocalDateTime arr = last.getArrivalTime();

            String depStr = dep != null ? formatDateTime(dep) : "-";
            String arrStr = arr != null ? formatDateTime(arr) : "-";

            long delayMinutes = totalDelayPerTrain.getOrDefault(train.getId(), 0L);
            String status = delayMinutes <= 0 ? "On time" : "Delayed " + delayMinutes + " min";

            rows.add(new UpcomingTrainRow(
                    trainIdStr,
                    routeName,
                    operatorName,
                    depStr,
                    arrStr,
                    status
            ));
        }

        return rows;
    }

    private Map<Long, Long> computeTotalDelayPerTrain(ConflictResolutionResult result) {
        Map<Long, Long> map = new HashMap<>();
        if (result == null) {
            return map;
        }
        for (ConflictResolutionDecision d : result.getDecisions()) {
            if (d.getDelay() == null) {
                continue;
            }
            long minutes = d.getDelay().toMinutes();
            if (minutes <= 0) {
                continue;
            }
            long id = d.getDelayedTrain().getId();
            Long current = map.get(id);
            if (current == null) {
                current = 0L;
            }
            map.put(id, current + minutes);
        }
        return map;
    }

    private String formatDateTime(LocalDateTime dt) {
        if (dt == null) {
            return "-";
        }
        return dt.format(TABLE_TIME_FORMATTER); // e.g. 21-Nov-2025 09:25
    }

    // -------------------------------------------------------------------------
    // MAP
    // -------------------------------------------------------------------------

    private void openInfrastructureMapWindow() {
        Stage mapStage = new Stage();
        mapStage.setTitle("Infrastructure Map");

        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();

        String html = buildMapHtml();
        engine.loadContent(html, "text/html");

        Scene scene = new Scene(webView, 1000, 700);
        mapStage.setScene(scene);
        mapStage.show();
    }

    private String buildMapHtml() {
        StringBuilder sb = new StringBuilder();

        sb.append("<!DOCTYPE html>");
        sb.append("<html><head><meta charset='UTF-8'>");
        sb.append("<title>Infrastructure Map</title>");
        sb.append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");

        sb.append("<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css' ");
        sb.append("integrity='sha256-p4NxAoJBhIIN+hmNHrzRCf9tD/miZyoHS5obTRR9BMY=' crossorigin=''/>");

        sb.append("<style>");
        sb.append("html, body {margin:0; padding:0; height:100%; background:#020617;}");
        sb.append("#map {height:100%; width:100%;}");
        sb.append(".leaflet-tile {");
        sb.append("  filter: invert(1) hue-rotate(215deg) saturate(1.4) ");
        sb.append("          brightness(0.75) contrast(1.1);");
        sb.append("}");
        sb.append("</style>");

        sb.append("</head><body>");
        sb.append("<div id='map'></div>");

        sb.append("<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js' ");
        sb.append("integrity='sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo=' crossorigin=''></script>");

        sb.append("<script>");
        sb.append("var map = L.map('map', {zoomControl:true}).setView([39.6, -8.0], 6);");
        sb.append("L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {");
        sb.append("  maxZoom: 19,");
        sb.append("  attribution: '&copy; OpenStreetMap contributors'");
        sb.append("}).addTo(map);");

        List<Station> stations = db.findAllStations();
        for (Station s : stations) {
            double lat = s.getLatitude();
            double lon = s.getLongitude();
            String name = (s.getName() == null) ? ("Station " + s.getId()) : s.getName();

            sb.append("L.circleMarker([")
                    .append(lat).append(",").append(lon).append("], {")
                    .append("radius: 4,")
                    .append("color: '#38bdf8',")
                    .append("weight: 1,")
                    .append("fillColor: '#0ea5e9',")
                    .append("fillOpacity: 0.75")
                    .append("})")
                    .append(".addTo(map)")
                    .append(".bindPopup('Station ")
                    .append(escapeJs(name))
                    .append("');");
        }

        sb.append("</script>");
        sb.append("</body></html>");

        return sb.toString();
    }

    private String escapeJs(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("'", "\\'");
    }

    // -------------------------------------------------------------------------
    // DTO for table
    // -------------------------------------------------------------------------

    public static class UpcomingTrainRow {
        private final String trainId;
        private final String routeName;
        private final String operatorName;
        private final String departureTime;
        private final String eta;
        private final String status;

        public UpcomingTrainRow(String trainId,
                                String routeName,
                                String operatorName,
                                String departureTime,
                                String eta,
                                String status) {
            this.trainId = trainId;
            this.routeName = routeName;
            this.operatorName = operatorName;
            this.departureTime = departureTime;
            this.eta = eta;
            this.status = status;
        }

        public String getTrainId() {
            return trainId;
        }

        public String getRouteName() {
            return routeName;
        }

        public String getOperatorName() {
            return operatorName;
        }

        public String getDepartureTime() {
            return departureTime;
        }

        public String getEta() {
            return eta;
        }

        public String getStatus() {
            return status;
        }
    }
}