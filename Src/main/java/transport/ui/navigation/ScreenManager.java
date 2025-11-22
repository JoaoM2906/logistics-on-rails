package transport.ui.navigation;

import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;
import transport.app.SchedulingAppService;
import transport.ui.views.DashboardView;
import transport.ui.views.MainMenuView;
// import transport.ui.views.SimulationView;  // quando tiveres
// import transport.ui.views.TrainDispatchView; // quando tiveres

/**
 * Manages which screen (view) is visible in the center of the app.
 */
public class ScreenManager {

    private final SchedulingAppService appService;
    private final BorderPane contentRoot;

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
        MainMenuView view = new MainMenuView(appService, this);
        contentRoot.setCenter(view.getRoot());
    }

    /**
     * Show dashboard.
     */
    public void showDashboard() {
        DashboardView view = new DashboardView(appService);
        contentRoot.setCenter(view.getRoot());
    }

    /**
     * Show traffic simulation view.
     * For já, se não tiveres SimulationView, mostramos um placeholder.
     */
    public void showSimulation() {
        // TODO: substituir por SimulationView quando estiver implementada
        StackPane placeholder = new StackPane();
        placeholder.setAlignment(Pos.CENTER);
        placeholder.getChildren().add(new Label("Traffic Simulation view (por implementar)"));
        contentRoot.setCenter(placeholder);
    }

    /**
     * Show train dispatch screen.
     * Por enquanto, só um placeholder.
     */
    public void showTrainDispatch() {
        // TODO: substituir por TrainDispatchView quando estiver implementada
        StackPane placeholder = new StackPane();
        placeholder.setAlignment(Pos.CENTER);
        placeholder.getChildren().add(new Label("Train Dispatch view (por implementar)"));
        contentRoot.setCenter(placeholder);
    }
}