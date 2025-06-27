package de.hsrm.mi.schoenerWohnen.gui;

import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainWindow {

    private final Stage stage;
    private final MainController controller;

    private final MenuOverlay menuOverlay;
    private final ToolBarPane toolBarPane;
    private final FurnitureObjectPane furnitureObjectPane;

    public MainWindow(Stage stage, MainController controller) {
        this.stage = stage;
        this.controller = controller;

        BorderPane root = new BorderPane();

        this.toolBarPane = new ToolBarPane(controller);
        this.menuOverlay = new MenuOverlay(controller);
        this.furnitureObjectPane = new FurnitureObjectPane(controller);

        Scene scene = new Scene(root, 1200, 800);
        stage.setScene(scene);
        stage.show();
    }

    public FurnitureObjectPane getFurnitureObjectPane() {
        return furnitureObjectPane;
    }

    public ToolBarPane getToolBarPane() {
        return toolBarPane;
    }

    public MenuOverlay getMenuOverlay() {
        return menuOverlay;
    }
}
