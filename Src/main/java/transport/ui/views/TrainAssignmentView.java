package transport.ui.views;

import javafx.scene.layout.VBox;
import transport.app.SchedulingAppService;
import transport.app.trainassignment.TrainAssignmentService;
import transport.ui.navigation.ScreenManager;

public class TrainAssignmentView {

    private final VBox root;
    private TrainAssignmentService service = null;

    public TrainAssignmentView(TrainAssignmentService service) {
        this.service = service;
        this.root = new VBox(10);
        // Criar elementos UI (tabela, botões, etc.)
    }

    public TrainAssignmentView(SchedulingAppService appService, ScreenManager screenManager) {

        root = null;
    }

    public VBox getRoot() {
        return root;
    }

    // opcional: mantém compatibilidade
    public VBox getContentRoot() {
        return root;
    }
}
