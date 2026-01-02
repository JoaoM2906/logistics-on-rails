package transport.ui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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
        // Background
        StackPane background = new StackPane();
        background.setPadding(new Insets(40));
        background.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");

        // Card
        BorderPane card = new BorderPane();
        card.setPadding(new Insets(30));
        card.setPrefWidth(1100);
        card.setMaxWidth(1250);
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

        // Header
        VBox header = new VBox(8);
        header.setAlignment(Pos.TOP_LEFT);

        Label title = new Label("ESINF Sprint 3 - US15 (Risk-Aware Shortest Paths)");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        Label subtitle = new Label("Shortest paths by cost (Bellman-Ford) + negative-cycle detection.");
        subtitle.setTextFill(Color.web("#cbd5f5"));
        subtitle.setFont(Font.font("System", 14));

        header.getChildren().addAll(title, subtitle);
        card.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 18, 0));

        // Inputs row
        HBox inputs = new HBox(10);
        inputs.setAlignment(Pos.CENTER_LEFT);

        Label fromLbl = smallLabel("From:");
        TextField fromField = new TextField();
        fromField.setPromptText("Source stid (e.g. 12)");
        fromField.setPrefWidth(220);

        Label toLbl = smallLabel("To:");
        TextField toField = new TextField();
        toField.setPromptText("Target stid (e.g. 77)");
        toField.setPrefWidth(220);

        Button runBtn = createToolbarButton("Run US15");
        Button sampleBtn = createToolbarButton("Show sample IDs");
        Button exampleBtn = createToolbarButton("Find reachable example");
        Button cycleBtn = createToolbarButton("Find negative cycle");

        inputs.getChildren().addAll(
                fromLbl, fromField,
                toLbl, toField,
                runBtn, sampleBtn, exampleBtn, cycleBtn
        );

        // Output
        TextArea output = new TextArea();
        output.setEditable(false);
        output.setWrapText(true);
        output.setPrefHeight(620);
        output.setStyle(
                "-fx-control-inner-background: rgba(15,23,42,0.65);" +
                        "-fx-text-fill: #e5e7eb;" +
                        "-fx-font-family: 'Consolas';" +
                        "-fx-font-size: 13px;" +
                        "-fx-highlight-fill: rgba(226, 232, 240, 0.25);" +
                        "-fx-highlight-text-fill: #ffffff;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-color: rgba(148,163,184,0.35);" +
                        "-fx-border-width: 1;"
        );

        VBox center = new VBox(12, inputs, output);
        center.setAlignment(Pos.TOP_LEFT);
        card.setCenter(center);

        // Actions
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

        VBox wrap = new VBox(card);
        wrap.setAlignment(Pos.CENTER);
        background.getChildren().add(wrap);

        return background;
    }

    private Label smallLabel(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.web("#e5e7eb"));
        l.setFont(Font.font("System", FontWeight.BOLD, 13));
        return l;
    }

    private Button createToolbarButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-background-color: rgba(245, 230, 211, 0.10);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: rgba(224, 201, 166, 0.8);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #f9fafb;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }
}
