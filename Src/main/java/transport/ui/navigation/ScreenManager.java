package transport.ui.navigation;

import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;
import transport.app.SchedulingAppService;
import transport.ui.views.DashboardView;
import transport.ui.views.MainMenuView;
import transport.ui.views.SimulationView;  // AGORA vamos usar mesmo esta

/**
 * Manages which screen (view) is visible in the center of the app.
 */
public class ScreenManager {

    private final SchedulingAppService appService;
    private final BorderPane contentRoot;

    // guardamos instâncias para evitar recriar sempre
    private MainMenuView mainMenuView;
    private DashboardView dashboardView;
    private SimulationView simulationView;

    public ScreenManager(SchedulingAppService appService) {
        this.appService = appService;
        this.contentRoot = new BorderPane();
    }

    public Parent getContentRoot() {
        return contentRoot;
    }

    /**
     * Show the modern main menu screen.
     */
    public void showMainMenu() {
        if (mainMenuView == null) {
            mainMenuView = new MainMenuView(appService, this);
        }
        contentRoot.setCenter(mainMenuView.getRoot());
    }

    /**
     * Show dashboard.
     */
    public void showDashboard() {
        if (dashboardView == null) {
            dashboardView = new DashboardView(appService);
        }
        contentRoot.setCenter(dashboardView.getRoot());
    }

    /**
     * Show traffic simulation view (real UI, not placeholder).
     */
    public void showSimulation() {
        if (simulationView == null) {
            simulationView = new SimulationView(appService);
        }
        contentRoot.setCenter(simulationView);
    }

    /**
     * Show train dispatch screen.
     * Por enquanto, continua placeholder até criarmos a TrainDispatchView.
     */
    public void showTrainDispatch() {
        StackPane placeholder = new StackPane();
        placeholder.setAlignment(Pos.CENTER);
        placeholder.getChildren().add(new Label("Train Dispatch view (to be implemented)"));
        contentRoot.setCenter(placeholder);
    }
}
