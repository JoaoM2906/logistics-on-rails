//package transport.ui;
//
//import javafx.application.Application;
//import javafx.scene.Scene;
//import javafx.scene.control.Menu;
//import javafx.scene.control.MenuBar;
//import javafx.scene.control.MenuItem;
//import javafx.scene.layout.BorderPane;
//import javafx.stage.Stage;
//import transport.app.SchedulingAppService;
//import transport.calc.TrafficSimulator;
//import transport.calc.TimetableService;
//import transport.domain.memory.MemoryDb;
//import transport.ui.navigation.ScreenManager;
//
///**
// * Main JavaFX application entry point for the Rail Freight Scheduler UI.
// *
// * Responsibilities:
// * - bootstrap domain singletons
// * - create SchedulingAppService (façade)
// * - wire ScreenManager and main menu
// */
//public class RailSchedulerApp extends Application {
//
//    @Override
//    public void start(Stage primaryStage) {
//        // --- bootstrap domain layer ---
//        MemoryDb db = MemoryDb.getInstance();
//        TimetableService timetableService = new TimetableService();
//        TrafficSimulator trafficSimulator = new TrafficSimulator();
//
//        // --- application service for the UI ---
//        SchedulingAppService appService =
//                new SchedulingAppService(db, timetableService, trafficSimulator);
//
//        // --- screen manager (handles central content area) ---
//        ScreenManager screenManager = new ScreenManager(appService);
//
//        BorderPane root = new BorderPane();
//        root.setTop(createMainMenuBar(screenManager, primaryStage));
//        root.setCenter(screenManager.getContentRoot());
//
//        Scene scene = new Scene(root, 1200, 800);
//        primaryStage.setTitle("Rail Freight Scheduler");
//        primaryStage.setScene(scene);
//        primaryStage.show();
//
//        // default screen -> main menu moderno
//        screenManager.showMainMenu();
//    }
//
//    private MenuBar createMainMenuBar(ScreenManager screenManager, Stage stage) {
//        MenuBar menuBar = new MenuBar();
//        // style the top menu to match the dark theme
//        menuBar.setStyle("-fx-background-color: linear-gradient(to right, #0f172a, #1e293b); -fx-padding:4;");
//
//        // --- App / Navigation ---
//        Menu appMenu = new Menu("App");
//        MenuItem homeItem = new MenuItem("Main Menu");
//        homeItem.setOnAction(e -> screenManager.showMainMenu());
//
//        MenuItem dashboardItem = new MenuItem("Dashboard");
//        dashboardItem.setOnAction(e -> screenManager.showDashboard());
//
//        MenuItem simulationItem = new MenuItem("Traffic Simulation");
//        simulationItem.setOnAction(e -> screenManager.showSimulation());
//
//        MenuItem dispatchItem = new MenuItem("Train Dispatch");
//        dispatchItem.setOnAction(e -> screenManager.showTrainDispatch());
//
//        MenuItem routePlannerItem = new MenuItem("Route Planner (USLP08)");
//        routePlannerItem.setOnAction(e -> screenManager.showRoutePlanner());
//
//        MenuItem trainAssignmentItem = new MenuItem("Train Assignment (USLP09)");
//        trainAssignmentItem.setOnAction(e -> screenManager.showTrainAssignment());
//
//        MenuItem networkOptItem = new MenuItem("Network Optimization (USEI15)");
//        networkOptItem.setOnAction(e -> screenManager.showNetworkOptimization());
//
//        appMenu.getItems().addAll(homeItem, dashboardItem, simulationItem, dispatchItem, routePlannerItem, trainAssignmentItem, networkOptItem);
//
//        // --- File ---
//        Menu fileMenu = new Menu("File");
//        MenuItem exitItem = new MenuItem("Exit");
//        exitItem.setOnAction(e -> stage.close());
//        fileMenu.getItems().add(exitItem);
//
//        // --- Help ---
//        Menu helpMenu = new Menu("Help");
//        MenuItem aboutItem = new MenuItem("About");
//        aboutItem.setOnAction(e -> {
//            System.out.println("Rail Freight Scheduler - Prototype");
//        });
//        helpMenu.getItems().add(aboutItem);
//
//        menuBar.getMenus().addAll(appMenu, fileMenu, helpMenu);
//        return menuBar;
//    }
//
//    public static void main(String[] args) {
//        launch(args);
//    }
//}