package transport.ui.views;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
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
import transport.calc.TrainStartRequest;
import transport.domain.operations.Route;
import transport.domain.operations.Train;

/**
 * Train Dispatch screen:
 * - Allows the Freight Manager to dispatch a LIST of trains (not just 2).
 * - Each row = Train + Route (manual selection) + Planned departure datetime.
 * - Calls SchedulingAppService.simulateTraffic(...) with all rows.
 *
 * NOTE: For now, the scheduler still uses the Train's route in the domain.
 * The Route ComboBox lets the Freight Manager manually select the intended path,
 * which can later be wired into the timetable/traffic engine if needed.
 */
public class TrainDispatchView extends BorderPane {

    private static final DateTimeFormatter ISO_NO_SECONDS =
        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final SchedulingAppService appService;

    private final VBox rowsContainer;
    private final List<DispatchRow> rows = new ArrayList<DispatchRow>();

    private final Label errorLabel;
    private final Label summaryLabel;

    public TrainDispatchView(SchedulingAppService appService) {
        this.appService = appService;

        setPadding(new Insets(24));
        setStyle("-fx-background-color: linear-gradient(to bottom right, #020617, #0b1120);");

        VBox main = new VBox(16);
        main.setFillWidth(true);

        // --- Header ---
        Label title = new Label("Train Dispatch");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        Label subtitle = new Label(
            "Build a dispatch list with multiple trains, choose their routes and planned departure times,\n" +
                "then run the scheduler to compute timetables and conflicts."
        );
        subtitle.setTextFill(Color.web("#9ca3af"));
        subtitle.setFont(Font.font("System", 13));

        VBox headerBox = new VBox(4, title, subtitle);

        // --- Card ---
        VBox card = new VBox(18);
        card.setPadding(new Insets(18));
        card.setStyle(
            "-fx-background-color: rgba(15,23,42,0.96);" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;" +
                "-fx-border-color: rgba(148,163,184,0.5);" +
                "-fx-border-width: 1;"
        );

        // Header row (column names)
        GridPane headerRow = new GridPane();
        headerRow.setHgap(10);
        headerRow.setVgap(4);
        headerRow.setPadding(new Insets(0, 0, 6, 0));
        headerRow.setStyle(
            "-fx-background-color: rgba(15,23,42,1.0);" +
                "-fx-border-color: rgba(30,64,175,0.6);" +
                "-fx-border-width: 0 0 1 0;"
        );

        ColumnConstraints hc1 = new ColumnConstraints();
        hc1.setPercentWidth(35); // Train
        ColumnConstraints hc2 = new ColumnConstraints();
        hc2.setPercentWidth(30); // Route
        ColumnConstraints hc3 = new ColumnConstraints();
        hc3.setPercentWidth(25); // Departure
        ColumnConstraints hc4 = new ColumnConstraints();
        hc4.setPercentWidth(10); // Actions
        headerRow.getColumnConstraints().addAll(hc1, hc2, hc3, hc4);

        Label colTrain = createHeaderLabel("Train");
        Label colRoute = createHeaderLabel("Route");
        Label colDeparture = createHeaderLabel("Departure Date/Time");
        Label colActions = createHeaderLabel("Actions");

        headerRow.add(colTrain, 0, 0);
        headerRow.add(colRoute, 1, 0);
        headerRow.add(colDeparture, 2, 0);
        headerRow.add(colActions, 3, 0);

        // Rows container in a scroll pane
        rowsContainer = new VBox(8);
        rowsContainer.setFillWidth(true);

        ScrollPane rowsScroll = new ScrollPane(rowsContainer);
        rowsScroll.setFitToWidth(true);
        rowsScroll.setFitToHeight(true);
        rowsScroll.setPrefHeight(260);
        rowsScroll.setStyle(
            "-fx-background: transparent;" +
                "-fx-background-color: transparent;" +
                "-fx-control-inner-background: transparent;"
        );

        // Buttons row
        Button addButton = createBeigeButton("Add Train");
        addButton.setOnAction(e -> addRow(null, null, null));

        Button sampleButton = createGhostButton("Load Sample Dispatch");
        sampleButton.setOnAction(e -> loadSampleDispatch());

        Button clearButton = createGhostButton("Clear All");
        clearButton.setOnAction(e -> clearAllRows());

        Button runButton = createBeigeButton("Run Scheduler");
        runButton.setOnAction(e -> runScheduler());

        HBox buttonsRow = new HBox(10, addButton, sampleButton, clearButton, runButton);
        buttonsRow.setAlignment(Pos.CENTER_LEFT);
        buttonsRow.setPadding(new Insets(4, 0, 0, 0));

        // Error + summary labels
        errorLabel = new Label();
        errorLabel.setTextFill(Color.web("#f97373"));
        errorLabel.setFont(Font.font("System", 12));
        errorLabel.setWrapText(true);

        summaryLabel = new Label("No dispatch run yet.");
        summaryLabel.setTextFill(Color.web("#e5e7eb"));
        summaryLabel.setFont(Font.font("System", 12));
        summaryLabel.setWrapText(true);

        Region spacer = new Region();
        spacer.setPrefHeight(4);

        card.getChildren().addAll(headerRow, rowsScroll, buttonsRow, errorLabel, spacer, summaryLabel);
        VBox.setVgrow(rowsScroll, Priority.ALWAYS);

        main.getChildren().addAll(headerBox, card);
        VBox.setVgrow(card, Priority.ALWAYS);

        setCenter(main);

        // start with one empty row
        addRow(null, null, null);
    }

    public Parent getRoot() {
        return this;
    }

    // -------------------------------------------------------------------------
    // Row handling
    // -------------------------------------------------------------------------

    private static class DispatchRow {
        private final GridPane root;
        private final ComboBox<Train> trainCombo;
        private final ComboBox<Route> routeCombo;
        private final TextField departureField;
        private final Button removeButton;

        DispatchRow(GridPane root,
            ComboBox<Train> trainCombo,
            ComboBox<Route> routeCombo,
            TextField departureField,
            Button removeButton) {
            this.root = root;
            this.trainCombo = trainCombo;
            this.routeCombo = routeCombo;
            this.departureField = departureField;
            this.removeButton = removeButton;
        }
    }

    /**
     * Adds a new row to the dispatch list.
     *
     * @param preselectedTrain  train to pre-select (optional)
     * @param preselectedRoute  route to pre-select (optional, can be null)
     * @param defaultDateTime   departure date/time text (optional)
     */
    private void addRow(Train preselectedTrain, Route preselectedRoute, String defaultDateTime) {
        GridPane row = new GridPane();
        row.setHgap(10);
        row.setVgap(4);
        row.setPadding(new Insets(4, 0, 4, 0));
        row.setStyle(
            "-fx-background-color: rgba(15,23,42,0.90);" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-border-color: rgba(30,64,175,0.35);" +
                "-fx-border-width: 1;"
        );

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setPercentWidth(35);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setPercentWidth(30);
        ColumnConstraints c3 = new ColumnConstraints();
        c3.setPercentWidth(25);
        ColumnConstraints c4 = new ColumnConstraints();
        c4.setPercentWidth(10);
        row.getColumnConstraints().addAll(c1, c2, c3, c4);

        // Train ComboBox
        ComboBox<Train> trainCombo = new ComboBox<Train>();
        styleTrainCombo(trainCombo);
        trainCombo.setItems(FXCollections.observableArrayList(appService.listAllTrains()));
        if (preselectedTrain != null) {
            trainCombo.getSelectionModel().select(preselectedTrain);
        } else if (!trainCombo.getItems().isEmpty()) {
            trainCombo.getSelectionModel().select(0);
        }
        GridPane.setHgrow(trainCombo, Priority.ALWAYS);

        // Route ComboBox (manual route definition)
        ComboBox<Route> routeCombo = new ComboBox<Route>();
        styleRouteCombo(routeCombo);
        routeCombo.setItems(FXCollections.observableArrayList(appService.listAllRoutes()));
        GridPane.setHgrow(routeCombo, Priority.ALWAYS);

        // default selection for route:
        // 1) if explicit preselectedRoute != null -> that
        // 2) else if train has a route -> select that
        // 3) else first route in list
        Route initialRoute = preselectedRoute;
        if (initialRoute == null && trainCombo.getValue() != null) {
            initialRoute = trainCombo.getValue().getRoute();
        }
        if (initialRoute != null && routeCombo.getItems().contains(initialRoute)) {
            routeCombo.getSelectionModel().select(initialRoute);
        } else if (!routeCombo.getItems().isEmpty()) {
            routeCombo.getSelectionModel().select(0);
        }

        // When train changes, auto-align route to that train's route if present
        trainCombo.valueProperty().addListener((obs, oldTrain, newTrain) -> {
            if (newTrain != null && newTrain.getRoute() != null) {
                Route r = newTrain.getRoute();
                if (routeCombo.getItems().contains(r)) {
                    routeCombo.getSelectionModel().select(r);
                }
            }
        });

        // Departure field
        TextField depField = new TextField();
        depField.setPromptText("2025-11-21T08:00");
        styleTextField(depField);
        if (defaultDateTime != null) {
            depField.setText(defaultDateTime);
        }
        depField.setPrefWidth(220);
        GridPane.setHgrow(depField, Priority.SOMETIMES);

        // Remove button
        Button removeButton = createGhostButton("Remove");
        removeButton.setOnAction(e -> removeRow(row));
        removeButton.setMaxWidth(Double.MAX_VALUE);

        row.add(trainCombo, 0, 0);
        row.add(routeCombo, 1, 0);
        row.add(depField, 2, 0);
        row.add(removeButton, 3, 0);

        rowsContainer.getChildren().add(row);
        rows.add(new DispatchRow(row, trainCombo, routeCombo, depField, removeButton));
    }

    private void removeRow(GridPane rowNode) {
        rowsContainer.getChildren().remove(rowNode);
        rows.removeIf(r -> r.root == rowNode);
    }

    private void clearAllRows() {
        rowsContainer.getChildren().clear();
        rows.clear();
        errorLabel.setText("");
        summaryLabel.setText("No dispatch run yet.");
    }

    // -------------------------------------------------------------------------
    // Sample dispatch (demo)
    // -------------------------------------------------------------------------

    /**
     * Fills the list with 3–4 sample trains departing today
     * at 08:00, 10:00, 12:00, 14:00 (if enough trains exist),
     * with their own default routes selected.
     */
    private void loadSampleDispatch() {
        errorLabel.setText("");

        List<Train> trains = appService.listAllTrains();
        if (trains == null || trains.isEmpty()) {
            errorLabel.setText("No trains available in the system to build a sample dispatch.");
            return;
        }

        rowsContainer.getChildren().clear();
        rows.clear();

        LocalDateTime now = LocalDateTime.now();
        int[] hours = {8, 10, 12, 14};
        int count = Math.min(hours.length, trains.size());

        for (int i = 0; i < count; i++) {
            Train t = trains.get(i);
            LocalDateTime dt = now.withHour(hours[i]).withMinute(0).withSecond(0).withNano(0);
            String formatted = dt.format(ISO_NO_SECONDS);
            // use the train's route as default
            Route r = t.getRoute();
            addRow(t, r, formatted);
        }

        summaryLabel.setText("Sample dispatch loaded for today (" + count + " trains).");
    }

    // -------------------------------------------------------------------------
    // Run scheduler
    // -------------------------------------------------------------------------

    private void runScheduler() {
        errorLabel.setText("");
        summaryLabel.setText("");

        if (rows.isEmpty()) {
            errorLabel.setText("Please add at least one train to dispatch.");
            return;
        }

        List<TrainStartRequest> requests = new ArrayList<TrainStartRequest>();

        for (DispatchRow row : rows) {
            Train train = row.trainCombo.getValue();
            Route route = row.routeCombo.getValue(); // manual route (for now mostly informational)
            String txt = row.departureField.getText();

            if (train == null) {
                errorLabel.setText("One of the rows has no train selected.");
                return;
            }
            if (txt == null || txt.trim().isEmpty()) {
                errorLabel.setText("Please fill departure date/time for all trains.");
                return;
            }

            LocalDateTime dt;
            try {
                dt = LocalDateTime.parse(txt.trim());
            } catch (DateTimeParseException ex) {
                errorLabel.setText(
                    "Invalid date/time format in at least one row. " +
                        "Use: yyyy-MM-ddTHH:mm (e.g. 2025-11-21T08:00)."
                );
                return;
            }

            requests.add(new TrainStartRequest(train, route, dt));

        }

        if (requests.isEmpty()) {
            errorLabel.setText("No valid trains to dispatch.");
            return;
        }

        try {
            ConflictResolutionResult result = appService.simulateTraffic(requests);

            int trainsSimulated = result.getFinalTimetables().size();
            int conflicts = result.getOriginalConflicts().size();

            summaryLabel.setText(
                "Dispatch completed: " + trainsSimulated + " trains simulated, " +
                    conflicts + " conflicts detected (see Dashboard for KPIs)."
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            errorLabel.setText("Error while running scheduler: " + ex.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Styling helpers
    // -------------------------------------------------------------------------

    private Label createHeaderLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#cbd5f5"));
        l.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        return l;
    }

    private void styleTextField(TextField field) {
        field.setStyle(
            "-fx-background-color: rgba(15,23,42,0.95);" +
                "-fx-text-fill: #e5e7eb;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-border-color: rgba(148,163,184,0.7);" +
                "-fx-border-width: 1;" +
                "-fx-prompt-text-fill: #6b7280;"
        );
    }

    private void styleTrainCombo(ComboBox<Train> combo) {
        combo.setStyle(
            "-fx-background-color: rgba(15,23,42,0.95);" +
                "-fx-text-fill: #e5e7eb;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-border-color: rgba(148,163,184,0.7);" +
                "-fx-border-width: 1;"
        );

        combo.setConverter(new StringConverter<Train>() {
            @Override
            public String toString(Train train) {
                if (train == null) {
                    return "";
                }
                String id = String.valueOf(train.getId());

                String opName = "?";
                if (train.getOperator() != null) {
                    if (train.getOperator().getShortName() != null) {
                        opName = train.getOperator().getShortName();
                    } else if (train.getOperator().getName() != null) {
                        opName = train.getOperator().getName();
                    }
                }

                // AGORA: só Train + Operator
                return "Train " + id + " · " + opName;
            }

            @Override
            public Train fromString(String string) {
                return null;
            }
        });

        combo.setCellFactory(cb -> new ListCell<Train>() {
            @Override
            protected void updateItem(Train item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(combo.getConverter().toString(item));
                    setStyle(
                        "-fx-background-color: #020617;" +
                            "-fx-text-fill: #e5e7eb;"
                    );
                }
            }
        });

        combo.setButtonCell(new ListCell<Train>() {
            @Override
            protected void updateItem(Train item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(combo.getConverter().toString(item));
                    setStyle(
                        "-fx-background-color: transparent;" +
                            "-fx-text-fill: #e5e7eb;"
                    );
                }
            }
        });
    }

    private void styleRouteCombo(ComboBox<Route> combo) {
        combo.setStyle(
            "-fx-background-color: rgba(15,23,42,0.95);" +
                "-fx-text-fill: #e5e7eb;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 10;" +
                "-fx-border-color: rgba(148,163,184,0.7);" +
                "-fx-border-width: 1;"
        );

        combo.setConverter(new StringConverter<Route>() {
            @Override
            public String toString(Route route) {
                if (route == null) {
                    return "";
                }
                String name = (route.getName() != null) ? route.getName() : ("Route " + route.getId());
                String opName = "?";
                if (route.getOperator() != null) {
                    if (route.getOperator().getShortName() != null) {
                        opName = route.getOperator().getShortName();
                    } else if (route.getOperator().getName() != null) {
                        opName = route.getOperator().getName();
                    }
                }
                return name + " · " + opName;
            }

            @Override
            public Route fromString(String string) {
                return null;
            }
        });

        combo.setCellFactory(cb -> new ListCell<Route>() {
            @Override
            protected void updateItem(Route item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(combo.getConverter().toString(item));
                    setStyle(
                        "-fx-background-color: #020617;" +
                            "-fx-text-fill: #e5e7eb;"
                    );
                }
            }
        });

        combo.setButtonCell(new ListCell<Route>() {
            @Override
            protected void updateItem(Route item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(combo.getConverter().toString(item));
                    setStyle(
                        "-fx-background-color: transparent;" +
                            "-fx-text-fill: #e5e7eb;"
                    );
                }
            }
        });
    }

    private Button createBeigeButton(String text) {
        Button btn = new Button(text);
        btn.setPrefHeight(34);

        String baseStyle =
            "-fx-background-color: rgba(245, 230, 211, 0.12);" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-border-color: rgba(224, 201, 166, 0.9);" +
                "-fx-border-width: 1;" +
                "-fx-text-fill: #f9fafb;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 6 16 6 16;";

        String hoverStyle =
            "-fx-background-color: rgba(245, 230, 211, 0.22);" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-border-color: rgba(224, 201, 166, 1.0);" +
                "-fx-border-width: 1;" +
                "-fx-text-fill: #f9fafb;" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 6 16 6 16;" +
                "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));

        return btn;
    }

    private Button createGhostButton(String text) {
        Button btn = new Button(text);
        btn.setPrefHeight(34);

        String baseStyle =
            "-fx-background-color: transparent;" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-border-color: rgba(148,163,184,0.8);" +
                "-fx-border-width: 1;" +
                "-fx-text-fill: #e5e7eb;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 6 14 6 14;";

        String hoverStyle =
            "-fx-background-color: rgba(15,23,42,0.95);" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;" +
                "-fx-border-color: rgba(148,163,184,1.0);" +
                "-fx-border-width: 1;" +
                "-fx-text-fill: #f9fafb;" +
                "-fx-font-size: 13px;" +
                "-fx-padding: 6 14 6 14;" +
                "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));

        return btn;
    }
}
