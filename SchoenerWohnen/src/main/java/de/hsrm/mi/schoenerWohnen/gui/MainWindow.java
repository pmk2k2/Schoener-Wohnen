package de.hsrm.mi.schoenerWohnen.gui;

import de.hsrm.mi.schoenerWohnen.controller.MainController;
import de.hsrm.mi.schoenerWohnen.controller.MenuController;
import de.hsrm.mi.schoenerWohnen.controller.ToolBarController;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane.ToolType;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainWindow extends Application {

    private MenuOverlay menuOverlay;
    private ToolBarPane toolBarPane;
    private FurnitureObjectPane furnitureObjectPane;
    private CanvasPane canvasPane;
    BorderPane root;
    private boolean furniturePaneVisible = false;
    private MainController mainController;

    @Override
    public void start(Stage primaryStage) {
        mainController = new MainController();
        MenuController menuController = new MenuController(primaryStage, mainController);
        canvasPane = new CanvasPane();
        toolBarPane = new ToolBarPane();
        furnitureObjectPane = new FurnitureObjectPane();
        menuOverlay = new MenuOverlay(menuController);
        menuOverlay.setCanvasPane(canvasPane);

        // Controller verbindet Toolbar-Logik
        ToolBarController controller = new ToolBarController(
                toolBarPane,
                canvasPane,
                this::toggleFurniturePane);

        root = new BorderPane();
        VBox topArea = new VBox(menuOverlay);
        root.setTop(topArea);
        root.setLeft(toolBarPane);
        root.setCenter(canvasPane);

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Schöner Wohnen");
        primaryStage.show();
    }

    private void toggleFurniturePane() {
        if (furniturePaneVisible) {
            root.setRight(null);
        } else {
            root.setRight(furnitureObjectPane);
        }
        furniturePaneVisible = !furniturePaneVisible;
    }
}
