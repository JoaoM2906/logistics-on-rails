//package transport.ui.views;
//
//import javafx.geometry.Insets;
//import javafx.geometry.Pos;
//import javafx.scene.Parent;
//import javafx.scene.control.Button;
//import javafx.scene.control.Label;
//import javafx.scene.effect.DropShadow;
//import javafx.scene.layout.BorderPane;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.StackPane;
//import javafx.scene.layout.VBox;
//import javafx.scene.paint.Color;
//import javafx.scene.text.Font;
//import javafx.scene.text.FontWeight;
//import transport.app.SchedulingAppService;
//import transport.ui.navigation.ScreenManager;
//import javafx.application.Platform;
//
///**
// * Main menu screen with a modern, dashboard-like look.
// *
// * Shows big buttons to navigate to other "pages":
// * - Dashboard
// * - Traffic Simulation
// * - Train Dispatch
// */
//public class MainMenuView {
//
//    private final SchedulingAppService appService;
//    private final ScreenManager screenManager;
//    private final StackPane root;
//
//    public MainMenuView(SchedulingAppService appService, ScreenManager screenManager) {
//        this.appService = appService;
//        this.screenManager = screenManager;
//        this.root = buildUi();
//    }
//
//    public Parent getRoot() {
//        return root;
//    }
//
//    private StackPane buildUi() {
//        // --- Background container ---
//        StackPane background = new StackPane();
//        background.setPadding(new Insets(40));
//
//        // gradient background
//        background.setStyle(
//                "-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);"
//        );
//
//        // --- Main card in the center ---
//        BorderPane card = new BorderPane();
//        card.setPadding(new Insets(30));
//        card.setPrefWidth(800);
//        card.setMaxWidth(900);
//
//        card.setStyle(
//                "-fx-background-color: rgba(15,23,42,0.85);" +
//                        "-fx-background-radius: 24;" +
//                        "-fx-border-radius: 24;" +
//                        "-fx-border-color: rgba(148,163,184,0.6);" +
//                        "-fx-border-width: 1;"
//        );
//
//        DropShadow shadow = new DropShadow();
//        shadow.setRadius(25);
//        shadow.setOffsetX(0);
//        shadow.setOffsetY(15);
//        shadow.setColor(Color.color(0, 0, 0, 0.55));
//        card.setEffect(shadow);
//
//        // --- Header (title + subtitle) ---
//        VBox headerBox = new VBox(8);
//        headerBox.setAlignment(Pos.TOP_LEFT);
//
//        Label title = new Label("Rail Freight Scheduler");
//        title.setTextFill(Color.WHITE);
//        title.setFont(Font.font("System", FontWeight.BOLD, 32));
//
//        Label subtitle = new Label("Plan, simulate and monitor freight rail traffic.");
//        subtitle.setTextFill(Color.web("#cbd5f5"));
//        subtitle.setFont(Font.font("System", 15));
//
//        headerBox.getChildren().addAll(title, subtitle);
//
//        card.setTop(headerBox);
//        BorderPane.setMargin(headerBox, new Insets(0, 0, 25, 0));
//
//        // --- Center content: 2 columns of big buttons ---
//        HBox columns = new HBox(20);
//        columns.setAlignment(Pos.CENTER);
//
//        VBox leftCol = new VBox(18);
//        leftCol.setAlignment(Pos.CENTER_LEFT);
//
//        VBox rightCol = new VBox(18);
//        rightCol.setAlignment(Pos.CENTER_LEFT);
//
//        // All buttons share the same beige "secondary" style
//        Button dashboardBtn = createBeigeButton(
//                "Dashboard",
//                "Overview of trains, conflicts and key indicators"
//        );
//        dashboardBtn.setOnAction(e -> screenManager.showDashboard());
//
//        Button dispatchBtn = createBeigeButton(
//                "Train Dispatch",
//                "Define which trains and routes will be dispatched"
//        );
//        // 👉 AGORA vai mesmo para o Train Dispatch
//        dispatchBtn.setOnAction(e -> screenManager.showTrainDispatch());
//
//        Button simulationBtn = createBeigeButton(
//                "Traffic Simulation",
//                "Run the scheduler and detect conflicts and crossings"
//        );
//        simulationBtn.setOnAction(e -> screenManager.showSimulation());
//
//        Button exitBtn = createBeigeButton(
//                "Exit Application",
//                "Close the Rail Freight Scheduler"
//        );
//        exitBtn.setOnAction(e -> Platform.exit());
//
//        Button routePlannerBtn = createBeigeButton(
//                "Route Planner",
//                "Define/assign routes to pending freights (USLP08)"
//        );
//        routePlannerBtn.setOnAction(e -> screenManager.showRoutePlanner());
//
//        Button trainAssignmentBtn = createBeigeButton(
//                "Train Assignment",
//                "Assemble and assign trains to a route (USLP09)"
//        );
//        trainAssignmentBtn.setOnAction(e -> {
//            if (appService.getSelectedRoute() == null) {
//                System.out.println("No route selected. Use Route Planner first.");
//                return;
//            }
//            screenManager.showTrainAssignment();
//        });
//
//
//        Button networkOptBtn = createBeigeButton(
//                "Network Optimization",
//                "Network analysis and graph optimizations (ESINF)"
//        );
//
//        networkOptBtn.setOnAction(e -> screenManager.showNetworkOptimization());
//
//        Button upgradePlannerBtn = createBeigeButton(
//                "Upgrade Planner (US11)",
//                "Directed upgrade order / cycle detection (ESINF)"
//        );
//        upgradePlannerBtn.setOnAction(e -> screenManager.showUpgradePlanner());
//
//
//
//
//        leftCol.getChildren().addAll(dashboardBtn, simulationBtn, routePlannerBtn, networkOptBtn, upgradePlannerBtn);
//        rightCol.getChildren().addAll(dispatchBtn,trainAssignmentBtn ,exitBtn);
//
//        columns.getChildren().addAll(leftCol, rightCol);
//
//        card.setCenter(columns);
//
//        // --- Footer (small help text) ---
//        HBox footer = new HBox();
//        footer.setAlignment(Pos.CENTER_LEFT);
//
//        Label footerText = new Label("Tip: start with the Dashboard to get a global overview.");
//        footerText.setTextFill(Color.web("#94a3b8"));
//        footerText.setFont(Font.font("System", 13));
//
//        footer.getChildren().add(footerText);
//
//        card.setBottom(footer);
//        BorderPane.setMargin(footer, new Insets(25, 0, 0, 0));
//
//        // --- Wrap card in a centered container ---
//        VBox centerBox = new VBox();
//        centerBox.setAlignment(Pos.CENTER);
//        centerBox.getChildren().add(card);
//
//        background.getChildren().add(centerBox);
//
//        return background;
//    }
//
//    /**
//     * Single beige style used by all main menu buttons.
//     */
//    private Button createBeigeButton(String title, String description) {
//        Button btn = new Button();
//        btn.setMaxWidth(Double.MAX_VALUE);
//        btn.setMinWidth(260);
//        btn.setPrefHeight(80);
//
//        String baseStyle =
//                "-fx-background-color: rgba(245, 230, 211, 0.10);" +
//                        "-fx-background-radius: 18;" +
//                        "-fx-border-radius: 18;" +
//                        "-fx-border-color: rgba(224, 201, 166, 0.8);" +
//                        "-fx-border-width: 1;" +
//                        "-fx-text-fill: #f9fafb;" +
//                        "-fx-font-size: 16px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-alignment: CENTER_LEFT;" +
//                        "-fx-padding: 14 18 14 18;";
//
//        String hoverStyle =
//                "-fx-background-color: rgba(245, 230, 211, 0.20);" +
//                        "-fx-background-radius: 18;" +
//                        "-fx-border-radius: 18;" +
//                        "-fx-border-color: rgba(224, 201, 166, 1.0);" +
//                        "-fx-border-width: 1;" +
//                        "-fx-text-fill: #f9fafb;" +
//                        "-fx-font-size: 16px;" +
//                        "-fx-font-weight: bold;" +
//                        "-fx-alignment: CENTER_LEFT;" +
//                        "-fx-padding: 14 18 14 18;" +
//                        "-fx-cursor: hand;";
//
//        btn.setStyle(baseStyle);
//
//        Label titleLabel = new Label(title);
//        titleLabel.setTextFill(Color.web("#e5e7eb"));
//        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
//
//        Label descLabel = new Label(description);
//        descLabel.setTextFill(Color.web("#cbd5f5"));
//        descLabel.setFont(Font.font("System", 12));
//
//        VBox content = new VBox(4);
//        content.getChildren().addAll(titleLabel, descLabel);
//
//        HBox wrapper = new HBox();
//        wrapper.setAlignment(Pos.CENTER_LEFT);
//        wrapper.getChildren().add(content);
//
//        btn.setGraphic(wrapper);
//        btn.setText(null);
//
//        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
//        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
//
//        return btn;
//    }
//}