package transport.ui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import transport.app.SchedulingAppService;
import transport.app.UpgradePlannerService;

public class UpgradePlannerView {

    private final SchedulingAppService appService; // (não usado agora, mas fica consistente com o resto)
    private final StackPane root;
    private final UpgradePlannerService service;

    // ✅ CONSTRUTOR sem ScreenManager
    public UpgradePlannerView(SchedulingAppService appService) {
        this.appService = appService;

        String base = "src/main/java/warehouse/data/stationData/";
        this.service = new UpgradePlannerService(base + "station_to_station.csv");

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

        Label title = new Label("ESINF Sprint 3 - USEI11 (Directed Line Upgrade Plan)");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 28));

        Label subtitle = new Label("Topological order of upgrades (or cycle stations) + complexity.");
        subtitle.setTextFill(Color.web("#cbd5f5"));
        subtitle.setFont(Font.font("System", 14));

        header.getChildren().addAll(title, subtitle);
        card.setTop(header);
        BorderPane.setMargin(header, new Insets(0, 0, 18, 0));

        // Controls row
        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_LEFT);

        Button runBtn = createToolbarButton("Run US11");
        Button backBtn = createToolbarButton("Back");

        controls.getChildren().addAll(runBtn, backBtn);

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

        VBox center = new VBox(12, controls, output);
        center.setAlignment(Pos.TOP_LEFT);
        card.setCenter(center);

        // Actions
        runBtn.setOnAction(e -> output.setText(service.runUS11()));

        // ✅ Back agora fecha a janela (sem ScreenManager)
        backBtn.setOnAction(e -> backBtn.getScene().getWindow().hide());

        // Wrap
        VBox wrap = new VBox(card);
        wrap.setAlignment(Pos.CENTER);
        background.getChildren().add(wrap);

        return background;
    }

    private Button createToolbarButton(String text) {
        Button btn = new Button(text);
        btn.setPrefHeight(32);
        btn.setPadding(new Insets(6, 14, 6, 14));

        String baseStyle =
                "-fx-background-color: rgba(245, 230, 211, 0.10);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: rgba(224, 201, 166, 0.8);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #f9fafb;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: rgba(245, 230, 211, 0.20);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: rgba(224, 201, 166, 1.0);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #f9fafb;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));

        return btn;
    }
}
