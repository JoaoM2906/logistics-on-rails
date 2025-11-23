package transport.ui.navigation;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import transport.app.SchedulingAppService;
import transport.ui.views.DashboardView;
import transport.ui.views.MainMenuView;
import transport.ui.views.SimulationView;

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
     */
    public void showSimulation() {
        SimulationView view = new SimulationView(appService);
        contentRoot.setCenter(view.getRoot());
    }

    /**
     * Show train dispatch screen.
     * For now, just a placeholder.
     */
    public void showTrainDispatch() {
        StackPane placeholder = new StackPane();
        placeholder.setAlignment(Pos.CENTER);
        placeholder.getChildren().add(new Label("Train Dispatch view (to be implemented)"));
        contentRoot.setCenter(placeholder);
    }
}