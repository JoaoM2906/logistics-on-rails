package transport.ui.views;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import transport.app.SchedulingAppService;
import transport.app.trainassignment.TrainAssignmentService;
import transport.app.trainassignment.TrainAssignmentResult;
import transport.domain.operations.Route;
import transport.domain.operations.RouteStop;

import java.util.List;

public class TrainAssignmentView {

    private final VBox root;
    private final SchedulingAppService appService;

    public TrainAssignmentView(SchedulingAppService appService) {
        this.appService = appService;
        root = new VBox(10);
        root.setPadding(new Insets(20));

        Label title = new Label("Train Assignment (USLP09)");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        root.getChildren().add(title);

        Route selectedRoute = appService.getSelectedRoute();

        if (selectedRoute == null) {
            root.getChildren().add(new Label("No route selected. Please use Route Planner first."));
            return;
        }

        root.getChildren().add(new Label("Selected route: " + selectedRoute.getName()));

        // Listar paragens (USLP08)
        List<RouteStop> stops = appService.listRouteStopsByRouteId(selectedRoute.getId());
        if (!stops.isEmpty()) {
            root.getChildren().add(new Label("Start station: " + stops.get(0).getStation().getName()));
            root.getChildren().add(new Label("End station: " + stops.get(stops.size() - 1).getStation().getName()));
        }

        // Assign trains
        TrainAssignmentService trainAssignmentService = new TrainAssignmentService(appService.listAllTrains());
        TrainAssignmentResult result = trainAssignmentService.assignTrain(selectedRoute);

        root.getChildren().add(new Label("Trains in transit:"));
        for (String s : result.getTrainsInTransit()) {
            root.getChildren().add(new Label(s));
        }

        root.getChildren().add(new Label("Trains parked/available:"));
        for (String s : result.getTrainsParked()) {
            root.getChildren().add(new Label(s));
        }
    }

    public VBox getRoot() {
        return root;
    }
}
