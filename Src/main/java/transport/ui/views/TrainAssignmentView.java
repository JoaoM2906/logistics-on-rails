package transport.ui.views;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import transport.app.SchedulingAppService;
import transport.domain.operations.Route;

public class TrainAssignmentView {

    private final VBox root;
    private final SchedulingAppService appService;

    public TrainAssignmentView(SchedulingAppService appService) {
        this.appService = appService;

        root = new VBox(10);
        root.setPadding(new Insets(20));

        Label title = new Label("Train Assignment (USLP09)");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label info = new Label("This is where the train will be assembled and assigned to the route.");

        Route selectedRoute = appService.getSelectedRoute();

        Label routeLabel;
        if (selectedRoute == null) {
            routeLabel = new Label("No route selected. Please use Route Planner first.");
        } else {
            routeLabel = new Label("Selected route ID: " + selectedRoute.getId());
        }

        root.getChildren().addAll(title, info, routeLabel);
    }

    public VBox getRoot() {
        return root;
    }
}
