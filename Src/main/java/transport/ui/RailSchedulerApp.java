package transport.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import transport.app.SchedulingAppService;
import transport.calc.TrafficSimulator;
import transport.calc.TimetableService;
import transport.domain.memory.MemoryDb;
import transport.ui.navigation.ScreenManager;

/**
 * Main JavaFX application entry point for the Rail Freight Scheduler UI.
 *
 * Responsibilities:
 * - bootstrap domain singletons
 * - create SchedulingAppService (façade)
 * - wire ScreenManager and main menu
 */
public class RailSchedulerApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // --- bootstrap domain layer ---
        MemoryDb db = MemoryDb.getInstance();
        TimetableService timetableService = new TimetableService();
        TrafficSimulator trafficSimulator = new TrafficSimulator();

        // --- application service for the UI ---
        SchedulingAppService appService =
                new SchedulingAppService(db, timetableService, trafficSimulator);

        // --- screen manager (handles central content area) ---
        ScreenManager screenManager = new ScreenManager(appService);

        BorderPane root = new BorderPane();
        root.setTop(createMainMenuBar(screenManager, primaryStage));
        root.setCenter(screenManager.getContentRoot());

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setTitle("Rail Freight Scheduler");
        primaryStage.setScene(scene);
        primaryStage.show();

        // default screen
        screenManager.showDashboard();
    }

    private MenuBar createMainMenuBar(ScreenManager screenManager, Stage stage) {
        MenuBar menuBar = new MenuBar();

        // --- File ---
        Menu fileMenu = new Menu("File");
        MenuItem exitItem = new MenuItem("Exit");
        exitItem.setOnAction(e -> stage.close());
        fileMenu.getItems().add(exitItem);

        // --- View ---
        Menu viewMenu = new Menu("View");
        MenuItem dashboardItem = new MenuItem("Dashboard");
        dashboardItem.setOnAction(e -> screenManager.showDashboard());

        MenuItem simulationItem = new MenuItem("Traffic Simulation");
        simulationItem.setOnAction(e -> screenManager.showSimulation());

        viewMenu.getItems().addAll(dashboardItem, simulationItem);

        // --- Help ---
        Menu helpMenu = new Menu("Help");
        MenuItem aboutItem = new MenuItem("About");
        aboutItem.setOnAction(e -> {
            // Aqui podes mais tarde abrir um dialog "Sobre a aplicação"
            System.out.println("Rail Freight Scheduler - Prototype");
        });
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, viewMenu, helpMenu);
        return menuBar;
    }

    public static void main(String[] args) {
        launch(args);
    }
}