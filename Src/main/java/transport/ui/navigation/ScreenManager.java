//package transport.ui.navigation;
//
//import javafx.geometry.Pos;
//import javafx.scene.Parent;
//import javafx.scene.control.Label;
//import javafx.scene.layout.BorderPane;
//import javafx.scene.layout.StackPane;
//import transport.app.SchedulingAppService;
//import transport.ui.views.*;
//
//
///**
// * Manages which screen (view) is visible in the center of the app.
// */
//public class ScreenManager {
//
//    private final SchedulingAppService appService;
//    private final BorderPane contentRoot;
//
//    public ScreenManager(SchedulingAppService appService) {
//        this.appService = appService;
//        this.contentRoot = new BorderPane();
//    }
//
//    public Parent getContentRoot() {
//        return contentRoot;
//    }
//
//    /**
//     * Show the modern main menu screen.
//     */
//    private boolean trainAssignmentVisible = false;
//
//    private void clearPlannedIfLeavingTrainAssignment() {
//        if (trainAssignmentVisible) {
//            appService.setLastPlannedFreightTrainIds(null);
//            trainAssignmentVisible = false;
//        }
//    }
//
//    public void showMainMenu() {
//        clearPlannedIfLeavingTrainAssignment();
//        MainMenuView view = new MainMenuView(appService, this);
//        contentRoot.setCenter(view.getRoot());
//    }
//
//    /**
//     * Show dashboard.
//     */
//    public void showDashboard() {
//        clearPlannedIfLeavingTrainAssignment();
//        DashboardView view = new DashboardView(appService);
//        contentRoot.setCenter(view.getRoot());
//    }
//
//    /**
//     * Show traffic simulation view.
//     */
//    public void showSimulation() {
//        clearPlannedIfLeavingTrainAssignment();
//        SimulationView view = new SimulationView(appService);
//        contentRoot.setCenter(view.getRoot());
//    }
//
//    /**
//     * Show train dispatch screen.
//     * For now, just a placeholder.
//     */
//
//    public void showTrainDispatch() {
//        clearPlannedIfLeavingTrainAssignment();
//        TrainDispatchView view = new TrainDispatchView(appService);
//        contentRoot.setCenter(view.getRoot());
//    }
//
//    public void showRoutePlanner() {
//        clearPlannedIfLeavingTrainAssignment();
//        RoutePlannerView view = new RoutePlannerView(appService, this);
//        contentRoot.setCenter(view.getRoot());
//    }
//
//    public void showNetworkOptimization() {
//        clearPlannedIfLeavingTrainAssignment();
//        NetworkOptimizationView view = new NetworkOptimizationView();
//        contentRoot.setCenter(view.getRoot());
//    }
//
//    public void showTrainAssignment() {
//        TrainAssignmentView view = new TrainAssignmentView(appService);
//        contentRoot.setCenter(view.getRoot());
//        // mark that the Train Assignment screen is visible so we can clear planned trains
//        // when the user navigates away from it
//        this.trainAssignmentVisible = true;
//    }
//
//    public void showUpgradePlanner() {
//        UpgradePlannerView view = new UpgradePlannerView(appService, this);
//        contentRoot.setCenter(view.getRoot());
//    }
//
//
//}