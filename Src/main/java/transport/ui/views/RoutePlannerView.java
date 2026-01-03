//package transport.ui.views;
//
//import java.util.ArrayList;
//import java.util.List;
//
//import javafx.collections.FXCollections;
//import javafx.geometry.Insets;
//import javafx.geometry.Pos;
//import javafx.scene.Parent;
//import javafx.scene.control.Button;
//import javafx.scene.control.ComboBox;
//import javafx.scene.control.Label;
//import javafx.scene.control.ListCell;
//import javafx.scene.control.ListView;
//import javafx.scene.control.SelectionMode;
//import javafx.scene.control.TableColumn;
//import javafx.scene.control.TableView;
//import javafx.scene.control.cell.PropertyValueFactory;
//import javafx.scene.layout.BorderPane;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.Priority;
//import javafx.scene.layout.Region;
//import javafx.scene.layout.VBox;
//import javafx.scene.paint.Color;
//import javafx.scene.text.Font;
//import javafx.scene.text.FontWeight;
//import transport.app.SchedulingAppService;
//import transport.app.routeplanner.RoutePlan;
//import transport.app.routeplanner.RoutePlanStop;
//import transport.domain.operations.Freight;
//import transport.domain.operations.Route;
//import transport.ui.navigation.ScreenManager;
//
///**
// * USLP08 - Route Planner screen.
// */
//public class RoutePlannerView extends BorderPane {
//
//    private final SchedulingAppService appService;
//    private final ScreenManager screenManager;
//
//    private final ComboBox<Route> routeCombo;
//    private final ListView<Freight> freightList;
//    private final TableView<RoutePlanStopRow> planTable;
//    private final Label errorLabel;
//    private final Label infoLabel;
//
//    public RoutePlannerView(SchedulingAppService appService, ScreenManager screenManager) {
//        this.appService = appService;
//        this.screenManager = screenManager;
//
//        setPadding(new Insets(24));
//        setStyle("-fx-background-color: linear-gradient(to bottom right, #020617, #0b1120);");
//
//        VBox main = new VBox(16);
//        main.setFillWidth(true);
//
//        Label title = new Label("Route Planner (USLP08)");
//        title.setTextFill(Color.WHITE);
//        title.setFont(Font.font("System", FontWeight.BOLD, 28));
//
//        Label subtitle = new Label(
//                "Choose a route and pending freights. The system will generate an ordered list of stations\n" +
//                        "and show which freights are loaded/unloaded at each point."
//        );
//        subtitle.setTextFill(Color.web("#9ca3af"));
//        subtitle.setFont(Font.font("System", 13));
//
//        VBox headerBox = new VBox(4, title, subtitle);
//
//        VBox card = new VBox(14);
//        card.setPadding(new Insets(18));
//        card.setStyle(
//                "-fx-background-color: rgba(15,23,42,0.96);" +
//                        "-fx-background-radius: 18;" +
//                        "-fx-border-radius: 18;" +
//                        "-fx-border-color: rgba(148,163,184,0.5);" +
//                        "-fx-border-width: 1;"
//        );
//
//        HBox routeRow = new HBox(10);
//        routeRow.setAlignment(Pos.CENTER_LEFT);
//
//        Label routeLbl = new Label("Route:");
//        routeLbl.setTextFill(Color.web("#e5e7eb"));
//        routeLbl.setFont(Font.font("System", FontWeight.BOLD, 13));
//
//        routeCombo = new ComboBox<Route>();
//        routeCombo.setItems(FXCollections.observableArrayList(appService.listAllRoutes()));
//        routeCombo.setPrefWidth(520);
//        styleCombo(routeCombo);
//        routeCombo.setCellFactory(list -> new RouteCell());
//        routeCombo.setButtonCell(new RouteCell());
//        if (!routeCombo.getItems().isEmpty()) {
//            routeCombo.getSelectionModel().select(0);
//        }
//
//        Region routeSpacer = new Region();
//        HBox.setHgrow(routeSpacer, Priority.ALWAYS);
//
//        Button backBtn = createGhostButton("Back");
//        backBtn.setOnAction(e -> screenManager.showMainMenu());
//
//        routeRow.getChildren().addAll(routeLbl, routeCombo, routeSpacer, backBtn);
//
//        Label freightsLbl = new Label("Select Freights:");
//        freightsLbl.setTextFill(Color.web("#e5e7eb"));
//        freightsLbl.setFont(Font.font("System", FontWeight.BOLD, 13));
//
//        freightList = new ListView<Freight>();
//        freightList.setItems(FXCollections.observableArrayList(appService.listAllFreights()));
//        freightList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
//        freightList.setCellFactory(list -> new FreightCell());
//        freightList.setPrefHeight(120);
//        freightList.setStyle(
//                "-fx-control-inner-background: rgba(2,6,23,0.55);" +
//                        "-fx-background-color: transparent;" +
//                        "-fx-border-color: rgba(30,64,175,0.35);" +
//                        "-fx-border-radius: 10;" +
//                        "-fx-background-radius: 10;" +
//                        "-fx-text-fill: #e5e7eb;"
//        );
//
//
//
//        Button generateBtn = createBeigeButton("Generate Plan");
//        generateBtn.setOnAction(e -> generatePlan());
//
//        Button assignBtn = createBeigeButton("Assign Route");
//        assignBtn.setOnAction(e -> assignRoute());
//
//        // Explicit button to open the Train Assignment screen (USLP09).
//        // This prevents automatically navigating when assigning a route.
//        Button openAssignmentBtn = createBeigeButton("Open Train Assignment");
//        openAssignmentBtn.setOnAction(e -> screenManager.showTrainAssignment());
//        // disable when no route is selected in the combo
//        openAssignmentBtn.setDisable(routeCombo.getValue() == null);
//        routeCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
//            openAssignmentBtn.setDisable(newV == null);
//        });
//
//        HBox buttons = new HBox(10, generateBtn, assignBtn, openAssignmentBtn);
//
//        // Put freights in the left column
//        HBox listsBox = new HBox(16);
//        VBox freightBox = new VBox(8, freightsLbl, freightList);
//        HBox.setHgrow(freightBox, Priority.ALWAYS);
//        listsBox.getChildren().addAll(freightBox);
//
//        buttons.setAlignment(Pos.CENTER_LEFT);
//
//        errorLabel = new Label();
//        errorLabel.setTextFill(Color.web("#f97373"));
//        errorLabel.setFont(Font.font("System", 12));
//        errorLabel.setWrapText(true);
//
//        infoLabel = new Label("Tip: Select 1+ freights and click Generate Plan.");
//        infoLabel.setTextFill(Color.web("#e5e7eb"));
//        infoLabel.setFont(Font.font("System", 12));
//        infoLabel.setWrapText(true);
//
//        planTable = new TableView<RoutePlanStopRow>();
//        planTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
//        planTable.setPrefHeight(260);
//        planTable.setStyle(
//                "-fx-background-color: rgba(2,6,23,0.45);" +
//                        "-fx-border-color: rgba(148,163,184,0.25);" +
//                        "-fx-border-radius: 10;" +
//                        "-fx-background-radius: 10;"
//        );
//
//        TableColumn<RoutePlanStopRow, Integer> seqCol = new TableColumn<RoutePlanStopRow, Integer>("#");
//        seqCol.setCellValueFactory(new PropertyValueFactory<RoutePlanStopRow, Integer>("sequence"));
//        seqCol.setMaxWidth(60);
//
//        TableColumn<RoutePlanStopRow, String> stationCol = new TableColumn<RoutePlanStopRow, String>("Station");
//        stationCol.setCellValueFactory(new PropertyValueFactory<RoutePlanStopRow, String>("station"));
//
//        TableColumn<RoutePlanStopRow, String> loadCol = new TableColumn<RoutePlanStopRow, String>("Load");
//        loadCol.setCellValueFactory(new PropertyValueFactory<RoutePlanStopRow, String>("load"));
//
//        TableColumn<RoutePlanStopRow, String> unloadCol = new TableColumn<RoutePlanStopRow, String>("Unload");
//        unloadCol.setCellValueFactory(new PropertyValueFactory<RoutePlanStopRow, String>("unload"));
//
//        planTable.getColumns().addAll(seqCol, stationCol, loadCol, unloadCol);
//
//        card.getChildren().addAll(routeRow, listsBox, buttons, errorLabel, infoLabel, planTable);
//        VBox.setVgrow(planTable, Priority.ALWAYS);
//
//        main.getChildren().addAll(headerBox, card);
//        VBox.setVgrow(card, Priority.ALWAYS);
//
//        setCenter(main);
//    }
//
//    public Parent getRoot() {
//        return this;
//    }
//
//    private void generatePlan() {
//        errorLabel.setText("");
//
//        Route route = routeCombo.getValue();
//        if (route == null) {
//            errorLabel.setText("Please select a route.");
//            return;
//        }
//
//        List<Freight> selected = new ArrayList<Freight>(freightList.getSelectionModel().getSelectedItems());
//        if (selected.isEmpty()) {
//            errorLabel.setText("Please select at least one freight.");
//            return;
//        }
//
//        RoutePlan plan = appService.buildRoutePlan(route, selected);
//        planTable.setItems(FXCollections.observableArrayList(toRows(plan.getStops())));
//        // remember which train ids were visible in the Route Planner so Train Assignment (USLP09)
//        // can show the same set of trains even if the user only assigned some of them
//        java.util.Set<Long> planned = new java.util.HashSet<>();
//        for (Freight f : selected) {
//            if (f != null && f.getTrain() != null) {
//                planned.add(f.getTrain().getId());
//            }
//        }
//        // Preserve previously planned trains (union) so the Traffic Manager keeps visibility
//        // of trains that were part of earlier plans unless explicitly cleared.
//        java.util.Set<Long> existing = appService.getLastPlannedFreightTrainIds();
//        existing.addAll(planned);
//        appService.setLastPlannedFreightTrainIds(existing);
//        infoLabel.setText("Generated plan for route '" + route.getName() + "' with " + selected.size() + " freight(s).");
//    }
//
//    private void assignRoute() {
//        errorLabel.setText("");
//
//        Route route = routeCombo.getValue();
//        if (route == null) {
//            errorLabel.setText("Please select a route.");
//            return;
//        }
//
//        List<Freight> selected = new ArrayList<Freight>(freightList.getSelectionModel().getSelectedItems());
//        if (selected.isEmpty()) {
//            errorLabel.setText("Please select at least one freight.");
//            return;
//        }
//
//        appService.assignRouteToFreights(route, selected);
//        // Remember the selected route so USLP09 can use it
//        appService.setSelectedRoute(route);
//
//        // Build a set of updated train IDs so the user sees which trains were affected
//        java.util.Set<Long> updatedTrains = new java.util.HashSet<>();
//        for (Freight f : selected) {
//            if (f != null && f.getTrain() != null) {
//                updatedTrains.add(f.getTrain().getId());
//            }
//        }
//        if (updatedTrains.isEmpty()) {
//            infoLabel.setText("Assigned route '" + route.getName() + "' to " + selected.size() + " freight train(s).");
//        } else {
//            infoLabel.setText("Assigned route '" + route.getName() + "' to " + selected.size() + " freight train(s). Updated trains: " + updatedTrains);
//        }
//    }
//
//    private static List<RoutePlanStopRow> toRows(List<RoutePlanStop> stops) {
//        List<RoutePlanStopRow> rows = new ArrayList<RoutePlanStopRow>();
//        int i;
//        for (i = 0; i < stops.size(); i++) {
//            RoutePlanStop s = stops.get(i);
//            rows.add(new RoutePlanStopRow(
//                    s.getSequence(),
//                    s.getStationName(),
//                    join(s.getLoads()),
//                    join(s.getUnloads())
//            ));
//        }
//        return rows;
//    }
//
//    private static String join(List<String> items) {
//        if (items == null || items.isEmpty()) {
//            return "";
//        }
//        StringBuilder sb = new StringBuilder();
//        int i;
//        for (i = 0; i < items.size(); i++) {
//            if (i > 0) {
//                sb.append(", ");
//            }
//            sb.append(items.get(i));
//        }
//        return sb.toString();
//    }
//
//    public static class RoutePlanStopRow {
//        private final int sequence;
//        private final String station;
//        private final String load;
//        private final String unload;
//
//        public RoutePlanStopRow(int sequence, String station, String load, String unload) {
//            this.sequence = sequence;
//            this.station = station;
//            this.load = load;
//            this.unload = unload;
//        }
//
//        public int getSequence() { return sequence; }
//        public String getStation() { return station; }
//        public String getLoad() { return load; }
//        public String getUnload() { return unload; }
//    }
//
//    private static class RouteCell extends ListCell<Route> {
//        @Override
//        protected void updateItem(Route item, boolean empty) {
//            super.updateItem(item, empty);
//            if (empty || item == null) {
//                setText(null);
//                return;
//            }
//            setText("R" + item.getId() + " - " + item.getName());
//        }
//    }
//
//    private static class FreightCell extends ListCell<Freight> {
//        @Override
//        protected void updateItem(Freight item, boolean empty) {
//            super.updateItem(item, empty);
//            if (empty || item == null) {
//                setText(null);
//                return;
//            }
//            String desc = item.getDescription();
//            if (desc == null) {
//                desc = "";
//            }
//            setText("F" + item.getId() + " (Train " + (item.getTrain() != null ? item.getTrain().getId() : "?") + ") " + desc);
//        }
//    }
//
//
//
//    private static void styleCombo(ComboBox<?> cb) {
//        cb.setStyle(
//                "-fx-background-color: rgba(2,6,23,0.55);" +
//                        "-fx-border-color: rgba(30,64,175,0.35);" +
//                        "-fx-border-radius: 10;" +
//                        "-fx-background-radius: 10;" +
//                        "-fx-text-fill: #e5e7eb;"
//        );
//    }
//
//    private static Button createBeigeButton(String text) {
//        Button btn = new Button(text);
//        btn.setStyle(
//                "-fx-background-color: rgba(245, 230, 211, 0.15);" +
//                        "-fx-background-radius: 14;" +
//                        "-fx-border-radius: 14;" +
//                        "-fx-border-color: rgba(224, 201, 166, 0.85);" +
//                        "-fx-border-width: 1;" +
//                        "-fx-text-fill: #f9fafb;" +
//                        "-fx-font-size: 13px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-padding: 10 16 10 16;" +
//                        "-fx-cursor: hand;"
//        );
//        return btn;
//    }
//
//    private static Button createGhostButton(String text) {
//        Button btn = new Button(text);
//        btn.setStyle(
//                "-fx-background-color: transparent;" +
//                        "-fx-border-color: rgba(148,163,184,0.55);" +
//                        "-fx-border-radius: 14;" +
//                        "-fx-text-fill: #e5e7eb;" +
//                        "-fx-font-size: 13px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-padding: 10 16 10 16;" +
//                        "-fx-cursor: hand;"
//        );
//        return btn;
//    }
//}
