package transport.ui.views;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import transport.app.SchedulingAppService;
import transport.domain.operations.Route;
import transport.domain.operations.RouteStop;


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
            root.getChildren().addAll(title, info, routeLabel);
            return; // não continua se não houver rota
        }

        routeLabel = new Label("Selected route ID: " + selectedRoute.getId());

// buscar paragens da rota (USLP08)
        var stops = appService.listRouteStopsByRouteId(selectedRoute.getId());

        String startStation = stops.isEmpty()
                ? "Unknown"
                : stops.get(0).getStation().getName();

        String endStation = stops.isEmpty()
                ? "Unknown"
                : stops.get(stops.size() - 1).getStation().getName();

        Label startLabel = new Label("Start station: " + startStation);
        Label endLabel = new Label("End station: " + endStation);

        root.getChildren().addAll(title, info, routeLabel, startLabel, endLabel);


        root.getChildren().addAll(title, info, routeLabel);
    }

    public VBox getRoot() {
        return root;
    }
}
