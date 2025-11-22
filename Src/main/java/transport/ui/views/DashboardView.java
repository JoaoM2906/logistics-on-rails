package transport.ui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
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
import transport.app.SchedulingAppService;

/**
 * Main dashboard of the application:
 * - Header with title and subtitle
 * - KPI cards (mock values for now)
 * - Action buttons (navigation placeholders)
 * - Table with upcoming trains (mock)
 *
 * All text is in English; styling aims for a modern look.
 */
public class DashboardView {

    private final SchedulingAppService appService;
    private final BorderPane root;

    public DashboardView(SchedulingAppService appService) {
        this.appService = appService;
        this.root = buildUi();
    }

    public Parent getRoot() {
        return root;
    }

    private BorderPane buildUi() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(24));

        // Dark background, slightly bluish
        pane.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #020617, #020617 40%, #0f172a);"
        );

        // ---------- TOP: header ----------
        VBox headerBox = new VBox(6);
        headerBox.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Rail Freight Scheduler");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        Label subtitle = new Label("Plan train dispatches, simulate traffic and manage conflicts.");
        subtitle.setTextFill(Color.web("#cbd5f5"));
        subtitle.setFont(Font.font("System", 14));

        headerBox.getChildren().addAll(title, subtitle);

        pane.setTop(headerBox);
        BorderPane.setMargin(headerBox, new Insets(0, 0, 20, 0));

        // ---------- CENTER: KPIs + action buttons + table ----------
        VBox centerBox = new VBox(20);

        // KPIs row
        HBox kpiRow = new HBox(16);
        kpiRow.setAlignment(Pos.CENTER_LEFT);

        kpiRow.getChildren().addAll(
                createKpiCard("Active trains", "2"),
                createKpiCard("Routes with conflicts", "0"),
                createKpiCard("Next dispatch", "Today 08:00")
        );

        // Action buttons row (beige style)
        HBox actionsRow = new HBox(16);
        actionsRow.setAlignment(Pos.CENTER_LEFT);

        Button dispatchButton = createPrimaryActionButton("Dispatch trains");
        Button simulationButton = createPrimaryActionButton("Run traffic simulation");
        Button conflictsButton = createPrimaryActionButton("Conflicts & crossings");
        Button infraButton = createSecondaryActionButton("Infrastructure");

        // NOTE: for now these buttons are placeholders.
        // Later you can wire them to ScreenManager (e.g. screenManager.showDispatch()).
        dispatchButton.setOnAction(e -> {
            System.out.println("[UI] Dispatch trains clicked (navigation placeholder)");
        });
        simulationButton.setOnAction(e -> {
            System.out.println("[UI] Run traffic simulation clicked (navigation placeholder)");
        });
        conflictsButton.setOnAction(e -> {
            System.out.println("[UI] Conflicts & crossings clicked (navigation placeholder)");
        });
        infraButton.setOnAction(e -> {
            System.out.println("[UI] Infrastructure clicked (navigation placeholder)");
        });

        actionsRow.getChildren().addAll(dispatchButton, simulationButton, conflictsButton, infraButton);

        // Stretch spacer for KPIs row
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        kpiRow.getChildren().add(spacer);

        // Table card
        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(16));
        tableCard.setStyle(
                "-fx-background-color: rgba(15,23,42,0.9);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.4);" +
                        "-fx-border-width: 1;"
        );

        Label tableTitle = new Label("Upcoming trains");
        tableTitle.setTextFill(Color.WHITE);
        tableTitle.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));

        TableView<TrainRow> table = createUpcomingTrainsTable();

        tableCard.getChildren().addAll(tableTitle, table);
        VBox.setVgrow(table, Priority.ALWAYS);

        centerBox.getChildren().addAll(kpiRow, actionsRow, tableCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        pane.setCenter(centerBox);

        return pane;
    }

    // --- KPI card with dark background and soft border ---
    private VBox createKpiCard(String label, String value) {
        VBox box = new VBox(4);
        box.setPadding(new Insets(14, 18, 14, 18));
        box.setStyle(
                "-fx-background-color: rgba(15,23,42,0.95);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.4);" +
                        "-fx-border-width: 1;"
        );

        Label valueLabel = new Label(value);
        valueLabel.setTextFill(Color.WHITE);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 22));

        Label nameLabel = new Label(label);
        nameLabel.setTextFill(Color.web("#9ca3af"));
        nameLabel.setFont(Font.font("System", 12));

        box.getChildren().addAll(valueLabel, nameLabel);
        return box;
    }

    // --- Primary beige button (for main actions) ---
    private Button createPrimaryActionButton(String text) {
        Button btn = new Button(text);
        btn.setAlignment(Pos.CENTER);
        btn.setPadding(new Insets(10, 18, 10, 18));
        btn.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));

        // Beige style
        btn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f8ead5, #f0ddc0);" + // beige gradient
                        "-fx-text-fill: #3f2f23;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(120,95,70,0.5);" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        );

        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f5e0c1, #ecd1a5);" +
                        "-fx-text-fill: #3f2f23;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(120,95,70,0.8);" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        ));

        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f8ead5, #f0ddc0);" +
                        "-fx-text-fill: #3f2f23;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: rgba(120,95,70,0.5);" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        ));

        return btn;
    }

    // --- Secondary beige-outline button (less emphasis) ---
    private Button createSecondaryActionButton(String text) {
        Button btn = new Button(text);
        btn.setAlignment(Pos.CENTER);
        btn.setPadding(new Insets(10, 18, 10, 18));
        btn.setFont(Font.font("System", FontWeight.NORMAL, 13));

        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #f8ead5;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: #f8ead5;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        );

        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: rgba(248,234,213,0.08);" +
                        "-fx-text-fill: #f8ead5;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: #f8ead5;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        ));

        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #f8ead5;" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-radius: 20;" +
                        "-fx-border-color: #f8ead5;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;"
        ));

        return btn;
    }

    private TableView<TrainRow> createUpcomingTrainsTable() {
        TableView<TrainRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(400);

        table.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-table-cell-border-color: transparent;" +
                        "-fx-control-inner-background: transparent;" +
                        "-fx-control-inner-background-alt: transparent;" +
                        "-fx-text-background-color: #e5e7eb;"
        );

        TableColumn<TrainRow, String> colId = new TableColumn<>("Train");
        colId.setCellValueFactory(new PropertyValueFactory<>("trainId"));

        TableColumn<TrainRow, String> colRoute = new TableColumn<>("Route");
        colRoute.setCellValueFactory(new PropertyValueFactory<>("routeName"));

        TableColumn<TrainRow, String> colCompany = new TableColumn<>("Operator");
        colCompany.setCellValueFactory(new PropertyValueFactory<>("company"));

        TableColumn<TrainRow, String> colDeparture = new TableColumn<>("Departure");
        colDeparture.setCellValueFactory(new PropertyValueFactory<>("departureTime"));

        TableColumn<TrainRow, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(colId, colRoute, colCompany, colDeparture, colStatus);

        // Placeholder/mock data – later we will replace with real SchedulingAppService calls
        table.getItems().addAll(
                new TrainRow("5421", "Douro Route", "Medway", "Today 08:00", "Planned"),
                new TrainRow("5435", "Minho Route", "Medway", "Today 09:30", "Planned"),
                new TrainRow("6001", "North Line", "CP Carga", "Today 10:15", "Pending")
        );

        return table;
    }

    /**
     * Simple row model for the "Upcoming trains" table.
     */
    public static class TrainRow {
        private final String trainId;
        private final String routeName;
        private final String company;
        private final String departureTime;
        private final String status;

        public TrainRow(String trainId,
                        String routeName,
                        String company,
                        String departureTime,
                        String status) {
            this.trainId = trainId;
            this.routeName = routeName;
            this.company = company;
            this.departureTime = departureTime;
            this.status = status;
        }

        public String getTrainId() {
            return trainId;
        }

        public String getRouteName() {
            return routeName;
        }

        public String getCompany() {
            return company;
        }

        public String getDepartureTime() {
            return departureTime;
        }

        public String getStatus() {
            return status;
        }
    }
}