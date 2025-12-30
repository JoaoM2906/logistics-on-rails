package transport.ui.views;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import transport.app.trainassignment.TrainAssignmentService;

public class TrainAssignmentView {

    private final VBox root;
    private final TrainAssignmentService service;

    public TrainAssignmentView(TrainAssignmentService service) {
        this.service = service;

        this.root = new VBox(10);
        this.root.setPadding(new Insets(20));

        Label title = new Label("USLP09 – Train Assignment");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        root.getChildren().add(title);
    }

    public VBox getRoot() {
        return root;
    }
}
