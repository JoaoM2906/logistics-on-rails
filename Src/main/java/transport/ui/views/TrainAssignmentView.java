package transport.ui.views;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import transport.app.SchedulingAppService;
import transport.app.trainassignment.TrainAssignmentService;
import transport.app.trainassignment.TrainAssignmentResult;
import transport.domain.operations.Route;
import transport.domain.operations.RouteStop;

import java.util.List;

public class TrainAssignmentView extends BorderPane {

    private final SchedulingAppService appService;

    public TrainAssignmentView(SchedulingAppService appService) {
        this.appService = appService;

        setPadding(new Insets(24));
        setStyle("-fx-background-color: linear-gradient(to bottom right, #020617, #0b1120);");

        VBox card = new VBox(12);
        card.setPadding(new Insets(18));
        card.setStyle(
                "-fx-background-color: rgba(15,23,42,0.96);" +
                "-fx-background-radius: 14;" +
                "-fx-border-radius: 14;" +
                "-fx-border-color: rgba(148,163,184,0.25);" +
                "-fx-border-width: 1;"
        );

        Label title = new Label("Train Assignment (USLP09)");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        Label subtitle = new Label("Select trains to assemble and assign to the selected route.");
        subtitle.setTextFill(Color.web("#9ca3af"));
        subtitle.setFont(Font.font("System", 13));

        card.getChildren().addAll(title, subtitle);

        Route selectedRoute = appService.getSelectedRoute();

        if (selectedRoute == null) {
            Label noRoute = new Label("No route selected. Please use Route Planner first.");
            noRoute.setTextFill(Color.web("#f97373"));
            noRoute.setFont(Font.font("System", 13));
            card.getChildren().add(noRoute);
            setCenter(card);
            return;
        }

        Label sel = new Label("Selected route: " + selectedRoute.getName());
        sel.setTextFill(Color.web("#e5e7eb"));
        sel.setFont(Font.font("System", 14));
        card.getChildren().add(sel);

        List<RouteStop> stops = appService.listRouteStopsByRouteId(selectedRoute.getId());
        if (!stops.isEmpty()) {
            Label start = new Label("Start station: " + stops.get(0).getStation().getName());
            start.setTextFill(Color.web("#e5e7eb"));
            Label end = new Label("End station: " + stops.get(stops.size()-1).getStation().getName());
            end.setTextFill(Color.web("#e5e7eb"));
            card.getChildren().addAll(start, end);
        }

        TrainAssignmentService service = new TrainAssignmentService(appService.listAllTrains(), appService);
        TrainAssignmentResult result = service.assignTrain(selectedRoute);


        HBox lists = new HBox(18);
        lists.setPadding(new Insets(12,0,0,0));

        VBox transitBox = new VBox(8);
        Label transitLbl = new Label("Trains in transit:");
        transitLbl.setTextFill(Color.web("#cbd5f5"));

        // List of trains that already have a route assigned (in transit)
        ListView<String> transitList = new ListView<>();
        transitList.setItems(FXCollections.observableArrayList(result.getTrainsInTransit()));
        transitList.setPrefHeight(200);
        transitList.setPlaceholder(new Label("No trains currently in transit."));
        transitList.setStyle(
                "-fx-control-inner-background: rgba(2,6,23,0.85);" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: rgba(59,130,246,0.8);" +
                "-fx-border-width: 2;"
        );
        transitList.setCellFactory(lv -> new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setTextFill(Color.web("#e5e7eb"));
                    setStyle("-fx-padding: 6 8 6 8; -fx-background-color: transparent;");
                }
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                if (selected) {
                    setStyle("-fx-background-color: rgba(59,130,246,0.6); -fx-border-color: rgba(59,130,246,1); -fx-border-width:1; -fx-padding:6 8 6 8;");
                } else {
                    setStyle("-fx-padding: 6 8 6 8; -fx-background-color: transparent;");
                }
            }
        });

        transitBox.getChildren().addAll(transitLbl, transitList);

        VBox parkedBox = new VBox(8);
        Label parkedLbl = new Label("Trains parked/available:");
        parkedLbl.setTextFill(Color.web("#cbd5f5"));

        // List of trains that are READY (parked and available for assignment)
        ListView<String> parkedList = new ListView<>();
        parkedList.setItems(FXCollections.observableArrayList(result.getTrainsParked()));
        parkedList.setPrefHeight(200);
        parkedList.setPlaceholder(new Label("No parked/available trains."));
        parkedList.setStyle(
                "-fx-control-inner-background: rgba(2,6,23,0.85);" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: rgba(59,130,246,0.8);" +
                "-fx-border-width: 2;"
        );
        parkedList.setCellFactory(lv -> new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setTextFill(Color.web("#e5e7eb"));
                    setStyle("-fx-padding: 6 8 6 8; -fx-background-color: transparent;");
                }
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                if (selected) {
                    setStyle("-fx-background-color: rgba(59,130,246,0.6); -fx-border-color: rgba(59,130,246,1); -fx-border-width:1; -fx-padding:6 8 6 8;");
                } else {
                    setStyle("-fx-padding: 6 8 6 8; -fx-background-color: transparent;");
                }
            }
        });

        parkedBox.getChildren().addAll(parkedLbl, parkedList);

        // Waiting / not available trains
        VBox waitingBox = new VBox(8);
        Label waitingLbl = new Label("Trains waiting / not available:");
        waitingLbl.setTextFill(Color.web("#cbd5f5"));

        ListView<String> waitingList = new ListView<>();
        waitingList.setItems(FXCollections.observableArrayList(result.getTrainsWaiting()));
        waitingList.setPrefHeight(200);
        waitingList.setPlaceholder(new Label("No waiting trains."));
        waitingList.setStyle(
                "-fx-control-inner-background: rgba(2,6,23,0.85);" +
                "-fx-background-color: transparent;" +
                "-fx-border-color: rgba(59,130,246,0.8);" +
                "-fx-border-width: 2;"
        );
        waitingList.setCellFactory(lv -> new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setTextFill(Color.web("#e5e7eb"));
                    setStyle("-fx-padding: 6 8 6 8; -fx-background-color: transparent;");
                }
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                if (selected) {
                    setStyle("-fx-background-color: rgba(59,130,246,0.6); -fx-border-color: rgba(59,130,246,1); -fx-border-width:1; -fx-padding:6 8 6 8;");
                } else {
                    setStyle("-fx-padding: 6 8 6 8; -fx-background-color: transparent;");
                }
            }
        });

        waitingBox.getChildren().addAll(waitingLbl, waitingList);

        HBox.setHgrow(transitList, Priority.ALWAYS);
        HBox.setHgrow(parkedList, Priority.ALWAYS);
        HBox.setHgrow(waitingList, Priority.ALWAYS);

        lists.getChildren().addAll(transitBox, parkedBox, waitingBox);
        card.getChildren().add(lists);

        setCenter(card);
    }

    public Parent getRoot() {
        return this;
    }
}
