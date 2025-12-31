package transport.ui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import transport.app.NetworkOptimizationService;

public class NetworkOptimizationView {

    private final StackPane root;
    private final NetworkOptimizationService service;

    public NetworkOptimizationView() {
        String base = "Src/main/java/warehouse/data/stationData/";

        this.service = new NetworkOptimizationService(
                base + "stations.csv",
                base + "lines.csv"
        );

        this.root = buildUi();
    }

    public Parent getRoot() {
        return root;
    }

    private StackPane buildUi() {
        // --- Background container (igual ao MainMenu) ---
        StackPane background = new StackPane();
        background.setPadding(new Insets(40));
        background.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");

        // --- Main card ---
        BorderPane card = new BorderPane();
        card.setPadding(new Insets(30));
        card.setPrefWidth(1100);
        card.setMaxWidth(1200);

        card.setStyle(
                "-fx-background-color: rgba(15,23,42,0.85);" +
                        "-fx-background-radius: 24;" +
                        "-fx-border-radius: 24;" +
                        "-fx-border-color: rgba(148,163,184,0.6);" +
                        "-fx-border-width: 1;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setRadius(25);
        shadow.setOffsetX(0);
        shadow.setOffsetY(15);
        shadow.setColor(Color.color(0, 0, 0, 0.55));
        card.setEffect(shadow);

        // --- Header (title + subtitle) ---
        VBox headerBox = new VBox(8);
        headerBox.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("ESINF Sprint 3 - US15 (Risk-Aware Shortest Paths)");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 26));

        Label subtitle = new Label("Shortest paths by cost (Bellman-Ford) + negative-cycle detection.");
        subtitle.setTextFill(Color.web("#cbd5f5"));
        subtitle.setFont(Font.font("System", 14));

        headerBox.getChildren().addAll(title, subtitle);

        card.setTop(headerBox);
        BorderPane.setMargin(headerBox, new Insets(0, 0, 18, 0));

        // --- Inputs row ---
        HBox inputs = new HBox(10);
        inputs.setAlignment(Pos.CENTER_LEFT);

        Label fromLbl = new Label("From:");
        fromLbl.setTextFill(Color.web("#e5e7eb"));
        Label toLbl = new Label("To:");
        toLbl.setTextFill(Color.web("#e5e7eb"));

        TextField fromField = new TextField();
        fromField.setPromptText("Source stid (e.g. 12)");
        fromField.setPrefWidth(170);

        TextField toField = new TextField();
        toField.setPromptText("Target stid (e.g. 77)");
        toField.setPrefWidth(170);

        Button runBtn = new Button("Run US15");
        Button sampleBtn = new Button("Show sample IDs");
        Button exampleBtn = new Button("Find reachable example");
        Button cycleBtn = new Button("Find negative cycle");

        inputs.getChildren().addAll(
                fromLbl, fromField,
                toLbl, toField,
                runBtn, sampleBtn, exampleBtn, cycleBtn
        );

        // --- Output area (dark themed) ---
        TextArea output = new TextArea();
        output.setEditable(false);
        output.setWrapText(true);
        output.setPrefHeight(520);

        // TextArea styling to match dark theme
        output.setStyle(
                "-fx-control-inner-background: rgba(2,6,23,0.75);" +
                        "-fx-text-fill: #e5e7eb;" +
                        "-fx-highlight-fill: rgba(224,201,166,0.35);" +
                        "-fx-highlight-text-fill: #ffffff;" +
                        "-fx-border-color: rgba(148,163,184,0.35);" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        VBox center = new VBox(14);
        center.getChildren().addAll(inputs, output);

        card.setCenter(center);

        // --- Actions ---
        runBtn.setOnAction(e -> {
            try {
                int from = Integer.parseInt(fromField.getText().trim());
                int to = Integer.parseInt(toField.getText().trim());
                output.setText(service.runUS15(from, to));
            } catch (Exception ex) {
                output.setText("Please enter valid integer station IDs.");
            }
        });

        sampleBtn.setOnAction(e -> output.setText(service.sampleStationsWithDegree(40)));

        exampleBtn.setOnAction(e -> {
            int[] pair = service.findReachablePair();
            if (pair == null) {
                output.setText("Could not find a reachable example pair in this dataset.");
                return;
            }
            fromField.setText(String.valueOf(pair[0]));
            toField.setText(String.valueOf(pair[1]));
            output.setText("Suggested pair: from=" + pair[0] + " to=" + pair[1] + "\nClick Run US15.");
        });

        cycleBtn.setOnAction(e -> output.setText(service.findAnyNegativeCycleInDataset()));

        // --- Wrap card centered on background ---
        VBox centerBox = new VBox();
        centerBox.setAlignment(Pos.CENTER);
        centerBox.getChildren().add(card);

        background.getChildren().add(centerBox);
        return background;
    }
}
