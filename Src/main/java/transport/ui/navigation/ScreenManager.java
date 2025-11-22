package transport.ui.navigation;

import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import transport.app.SchedulingAppService;
import transport.ui.views.DashboardView;
import transport.ui.views.SimulationView;

/**
 * Manages switching between main screens of the application.
 *
 * The primary stage created in RailSchedulerApp will host this manager's
 * content root in its center.
 */
public class ScreenManager {

    private final SchedulingAppService appService;
    private final BorderPane contentRoot;

    private DashboardView dashboardView;
    private SimulationView simulationView;

    public ScreenManager(SchedulingAppService appService) {
        if (appService == null) {
            throw new IllegalArgumentException("appService must not be null");
        }
        this.appService = appService;
        this.contentRoot = new BorderPane();
    }

    /**
     * Root node that should be placed in the main layout center area.
     */
    public Parent getContentRoot() {
        return contentRoot;
    }

    public void showDashboard() {
        if (dashboardView == null) {
            dashboardView = new DashboardView(appService);
        }
        setContent(dashboardView);
    }

    public void showSimulation() {
        if (simulationView == null) {
            simulationView = new SimulationView(appService);
        }
        setContent(simulationView);
    }

    private void setContent(Parent view) {
        contentRoot.setCenter(view);
    }
}