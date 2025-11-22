package transport.ui.views;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import transport.app.SchedulingAppService;
import transport.domain.operations.Train;

/**
 * Simple dashboard showing high-level info and entry points.
 *
 * Only presentation logic: any real business data should come from
 * SchedulingAppService.
 */
public class DashboardView extends VBox {

    private final SchedulingAppService appService;

    public DashboardView(SchedulingAppService appService) {
        this.appService = appService;
        buildUi();
    }

    private void buildUi() {
        setPadding(new Insets(20));
        setSpacing(16);
        setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Rail Freight Scheduler");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label subtitle = new Label("Dashboard");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #555;");

        // Small info cards (counts)
        HBox cards = new HBox(16);
        cards.setAlignment(Pos.CENTER_LEFT);

        int trainCount = 0;
        try {
            List<Train> trains = appService.listAllTrains();
            if (trains != null) {
                trainCount = trains.size();
            }
        } catch (Exception e) {
            // in a real app, log / show error; here we keep it simple
            trainCount = 0;
        }

        VBox trainsCard = buildInfoCard("Trains configured", String.valueOf(trainCount));
        // podes acrescentar aqui cards para linhas, rotas, etc quando tiveres métodos no appService

        cards.getChildren().addAll(trainsCard);

        Label tips = new Label(
                "Tips:\n"
                        + "• Use the 'Traffic Simulation' screen to schedule and simulate dispatches.\n"
                        + "• Conflicts on single-track segments will be automatically detected.\n"
                        + "• Crossings may be scheduled at sidings or stations when available.");
        tips.setStyle("-fx-text-fill: #444;");

        getChildren().addAll(title, subtitle, cards, tips);
    }

    private VBox buildInfoCard(String label, String value) {
        VBox card = new VBox(4);
        card.setPadding(new Insets(12));
        card.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #ddd;"
                + "-fx-border-radius: 8; -fx-background-radius: 8;");
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label labelLabel = new Label(label);
        labelLabel.setStyle("-fx-text-fill: #555;");
        card.getChildren().addAll(valueLabel, labelLabel);
        return card;
    }
}