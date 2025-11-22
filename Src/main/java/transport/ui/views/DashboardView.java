package transport.ui.views;

import java.util.List;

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
import transport.domain.infrastructure.Station;
import transport.domain.memory.MemoryDb;

/**
 * Main dashboard view.
 *
 * - Left side: high-level KPIs (placeholder cards)
 * - Right side: Upcoming trains table
 * - Infrastructure card: opens a map window with stations plotted on a Europe map.
 */
public class DashboardView {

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

        kpiGrid.getChildren().add(createKpiCard("Total Trains Today", "12", "All dispatched services"));
        kpiGrid.getChildren().add(createKpiCard("Conflicts Detected", "3", "Before resolution"));
        kpiGrid.getChildren().add(createKpiCard("Average Delay", "7 min", "After conflict resolution"));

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

        Label upcomingTitle = new Label("Upcoming Trains");
        upcomingTitle.setTextFill(Color.web("#e5e7eb"));
        upcomingTitle.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));

        TableView<UpcomingTrainRow> table = createUpcomingTrainsTable();
        VBox.setVgrow(table, Priority.ALWAYS);

        upcomingCard.getChildren().addAll(upcomingTitle, table);

        // Infrastructure card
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
        table.setPrefHeight(300);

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

        TableColumn<UpcomingTrainRow, String> departureCol = new TableColumn<>("Departure");
        departureCol.setCellValueFactory(new PropertyValueFactory<>("departureTime"));

        TableColumn<UpcomingTrainRow, String> etaCol = new TableColumn<>("ETA");
        etaCol.setCellValueFactory(new PropertyValueFactory<>("eta"));

        TableColumn<UpcomingTrainRow, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(trainCol, routeCol, departureCol, etaCol, statusCol);

        table.getItems().add(new UpcomingTrainRow("5421", "Rota do Douro",
                "21-Nov-2025 08:00", "21-Nov-2025 10:07", "On time"));
        table.getItems().add(new UpcomingTrainRow("5435", "Rota do Minho",
                "21-Nov-2025 09:30", "21-Nov-2025 12:07", "Delayed 12 min"));
        table.getItems().add(new UpcomingTrainRow("5501", "Iberian Corridor",
                "21-Nov-2025 11:15", "21-Nov-2025 14:42", "Planned"));

        return table;
    }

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

        // Leaflet CSS
        sb.append("<link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css' ");
        sb.append("integrity='sha256-p4NxAoJBhIIN+hmNHrzRCf9tD/miZyoHS5obTRR9BMY=' crossorigin=''/>");

        // Night-blue style
        sb.append("<style>");
        sb.append("html, body {margin:0; padding:0; height:100%; background:#020617;}");
        sb.append("#map {height:100%; width:100%;}");

        // Filtro para transformar OSM normal em modo noite azul:
        // - invert(1) -> escurece fundo, ilumina estradas/cidades
        // - hue-rotate(215deg) -> puxa para azul
        // - brightness/contrast -> afina luminosidade
        sb.append(".leaflet-tile {");
        sb.append("  filter: invert(1) hue-rotate(215deg) saturate(1.4) ");
        sb.append("          brightness(0.75) contrast(1.1);");
        sb.append("}");
        sb.append("</style>");

        sb.append("</head><body>");
        sb.append("<div id='map'></div>");

        // Leaflet JS
        sb.append("<script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js' ");
        sb.append("integrity='sha256-20nQCchB9co0qIjJZRGuk2/Z9VM+kNiyxNV1lvTlZBo=' crossorigin=''></script>");

        sb.append("<script>");
        // Focar Portugal
        sb.append("var map = L.map('map', {zoomControl:true}).setView([39.6, -8.0], 6);");

        // OSM base (depois o filtro CSS faz o night-mode)
        sb.append("L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {");
        sb.append("  maxZoom: 19,");
        sb.append("  attribution: '&copy; OpenStreetMap contributors'");
        sb.append("}).addTo(map);");

        // Marcadores das estações: pequenos pontos azul-ciano, discretos
        java.util.List<transport.domain.infrastructure.Station> stations = db.findAllStations();
        for (transport.domain.infrastructure.Station s : stations) {
            double lat = s.getLatitude();
            double lon = s.getLongitude();
            String name = (s.getName() == null) ? ("Station " + s.getId()) : s.getName();

            sb.append("L.circleMarker([")
                    .append(lat).append(",").append(lon).append("], {")
                    .append("radius: 4,")                     // mais pequeno
                    .append("color: '#38bdf8',")              // contorno ciano suave
                    .append("weight: 1,")
                    .append("fillColor: '#0ea5e9',")          // azul ciano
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

    public static class UpcomingTrainRow {
        private final String trainId;
        private final String routeName;
        private final String departureTime;
        private final String eta;
        private final String status;

        public UpcomingTrainRow(String trainId,
                                String routeName,
                                String departureTime,
                                String eta,
                                String status) {
            this.trainId = trainId;
            this.routeName = routeName;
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