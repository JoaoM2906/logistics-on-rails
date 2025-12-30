package transport.ui.views;

import javafx.scene.layout.VBox;
import transport.app.trainassignment.TrainAssignmentResult;
import transport.app.trainassignment.TrainAssignmentService;
public class TrainAssignmentScreen {

    private VBox root;
    private TrainAssignmentService service;

    public TrainAssignmentScreen(TrainAssignmentService service) {
        this.service = service;
        this.root = new VBox();
        // Criar elementos UI (tabela, botões, etc.)
    }

    public VBox getContentRoot() {
        return root;
    }
}

