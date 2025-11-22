package transport.ui.views;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import transport.app.SchedulingAppService;
import transport.ui.navigation.ScreenManager;
import javafx.application.Platform;

/**
 * Main menu screen with a modern, dashboard-like look.
 *
 * Shows big buttons to navigate to other "pages":
 * - Dashboard
 * - Traffic Simulation
 * - (later) other features
 */
public class MainMenuView {

    private final SchedulingAppService appService;
    private final ScreenManager screenManager;
    private final StackPane root;

    public MainMenuView(SchedulingAppService appService, ScreenManager screenManager) {
        this.appService = appService;
        this.screenManager = screenManager;
        this.root = buildUi();
    }

    public Parent getRoot() {
        return root;
    }

    private StackPane buildUi() {
        // --- Background container ---
        StackPane background = new StackPane();
        background.setPadding(new Insets(40));

        // gradient background
        background.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);" // dark blue/grey
        );

        // --- Main card in the center ---
        BorderPane card = new BorderPane();
        card.setPadding(new Insets(30));
        card.setPrefWidth(800);
        card.setMaxWidth(900);

        card.setStyle(
                "-fx-background-color: rgba(15,23,42,0.85);" + // semi-transparent dark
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

        Label title = new Label("Rail Freight Scheduler");
        title.setTextFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 32));

        Label subtitle = new Label("Planeia, simula e controla o tráfego ferroviário de mercadorias.");
        subtitle.setTextFill(Color.web("#cbd5f5"));
        subtitle.setFont(Font.font("System", 15));

        headerBox.getChildren().addAll(title, subtitle);

        card.setTop(headerBox);
        BorderPane.setMargin(headerBox, new Insets(0, 0, 25, 0));

        // --- Center content: 2 columns of big buttons ---
        HBox columns = new HBox(20);
        columns.setAlignment(Pos.CENTER);

        VBox leftCol = new VBox(18);
        leftCol.setAlignment(Pos.CENTER_LEFT);

        VBox rightCol = new VBox(18);
        rightCol.setAlignment(Pos.CENTER_LEFT);

        // Buttons (primary actions)
        Button dashboardBtn = createPrimaryButton("Dashboard",
                "Visão geral de comboios, conflitos e KPIs do dia");
        dashboardBtn.setOnAction(e -> screenManager.showDashboard());

        Button dispatchBtn = createSecondaryButton("Planeamento de Trens",
                "Define que comboios e rotas vão ser despachados");
        // Ainda não tens a view de Dispatch; por agora podes só mostrar dashboard
        // ou, quando criares a TrainDispatchView, chama screenManager.showTrainDispatch().
        dispatchBtn.setOnAction(e -> {
            // TODO: substituir quando tiveres a TrainDispatchView pronta
            screenManager.showDashboard();
        });

        Button simulationBtn = createPrimaryButton("Simulação de Tráfego",
                "Corre o agendador, detecta conflitos e cruzamentos");
        simulationBtn.setOnAction(e -> screenManager.showSimulation());

        Button exitBtn = createGhostButton("Sair da aplicação",
                "Termina o Rail Freight Scheduler");
        exitBtn.setOnAction(e -> Platform.exit());

        leftCol.getChildren().addAll(dashboardBtn, simulationBtn);
        rightCol.getChildren().addAll(dispatchBtn, exitBtn);

        columns.getChildren().addAll(leftCol, rightCol);

        card.setCenter(columns);

        // --- Footer (small help text) ---
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_LEFT);

        Label footerText = new Label("Dica: começa pelo Dashboard para teres uma visão global.");
        footerText.setTextFill(Color.web("#94a3b8"));
        footerText.setFont(Font.font("System", 13));

        footer.getChildren().add(footerText);

        card.setBottom(footer);
        BorderPane.setMargin(footer, new Insets(25, 0, 0, 0));

        // --- Wrap card in a centered container ---
        VBox centerBox = new VBox();
        centerBox.setAlignment(Pos.CENTER);
        centerBox.getChildren().add(card);

        background.getChildren().add(centerBox);

        return background;
    }

    private Button createPrimaryButton(String title, String description) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setMinWidth(260);
        btn.setPrefHeight(80);

        btn.setStyle(
                "-fx-background-color: linear-gradient(to right, #6366f1, #22c55e);" +
                        "-fx-background-radius: 18;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;"
        );

        // Layout interno: titulo + descrição numa VBox
        Label titleLabel = new Label(title);
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));

        Label descLabel = new Label(description);
        descLabel.setTextFill(Color.web("#e5e7eb"));
        descLabel.setFont(Font.font("System", 12));

        VBox content = new VBox(4);
        content.getChildren().addAll(titleLabel, descLabel);

        HBox wrapper = new HBox();
        wrapper.setAlignment(Pos.CENTER_LEFT);
        wrapper.getChildren().add(content);

        btn.setGraphic(wrapper);
        btn.setText(null); // usamos só o graphic

        // efeito hover
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: linear-gradient(to right, #4f46e5, #16a34a);" +
                        "-fx-background-radius: 18;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;" +
                        "-fx-cursor: hand;"
        ));

        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: linear-gradient(to right, #6366f1, #22c55e);" +
                        "-fx-background-radius: 18;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;"
        ));

        return btn;
    }

    private Button createSecondaryButton(String title, String description) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setMinWidth(260);
        btn.setPrefHeight(80);

        btn.setStyle(
                "-fx-background-color: rgba(148,163,184,0.10);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.5);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));

        Label descLabel = new Label(description);
        descLabel.setTextFill(Color.web("#cbd5f5"));
        descLabel.setFont(Font.font("System", 12));

        VBox content = new VBox(4);
        content.getChildren().addAll(titleLabel, descLabel);

        HBox wrapper = new HBox();
        wrapper.setAlignment(Pos.CENTER_LEFT);
        wrapper.getChildren().add(content);

        btn.setGraphic(wrapper);
        btn.setText(null);

        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: rgba(148,163,184,0.18);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.7);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;" +
                        "-fx-cursor: hand;"
        ));

        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: rgba(148,163,184,0.10);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(148,163,184,0.5);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;"
        ));

        return btn;
    }

    private Button createGhostButton(String title, String description) {
        Button btn = new Button();
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setMinWidth(260);
        btn.setPrefHeight(80);

        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(248,250,252,0.4);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #e5e7eb;" +
                        "-fx-font-size: 15px;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setTextFill(Color.web("#e5e7eb"));
        titleLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 15));

        Label descLabel = new Label(description);
        descLabel.setTextFill(Color.web("#9ca3af"));
        descLabel.setFont(Font.font("System", 11));

        VBox content = new VBox(4);
        content.getChildren().addAll(titleLabel, descLabel);

        HBox wrapper = new HBox();
        wrapper.setAlignment(Pos.CENTER_LEFT);
        wrapper.getChildren().add(content);

        btn.setGraphic(wrapper);
        btn.setText(null);

        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: rgba(15,23,42,0.8);" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(248,250,252,0.7);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #f9fafb;" +
                        "-fx-font-size: 15px;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;" +
                        "-fx-cursor: hand;"
        ));

        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background-radius: 18;" +
                        "-fx-border-radius: 18;" +
                        "-fx-border-color: rgba(248,250,252,0.4);" +
                        "-fx-border-width: 1;" +
                        "-fx-text-fill: #e5e7eb;" +
                        "-fx-font-size: 15px;" +
                        "-fx-alignment: CENTER_LEFT;" +
                        "-fx-padding: 14 18 14 18;"
        ));

        return btn;
    }
}