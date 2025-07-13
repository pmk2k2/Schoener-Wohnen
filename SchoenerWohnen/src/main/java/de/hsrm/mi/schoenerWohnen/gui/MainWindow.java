package de.hsrm.mi.schoenerWohnen.gui;

import de.hsrm.mi.schoenerWohnen.controller.CanvasController;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
import de.hsrm.mi.schoenerWohnen.controller.MenuController;
import de.hsrm.mi.schoenerWohnen.controller.ToolBarController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainWindow extends Application {

    private MenuOverlay menuOverlay;
    private ToolBarPane toolBarPane;
    private FurnitureObjectPane furnitureObjectPane;
    private CanvasPane canvasPane;
    private BorderPane root;
    private boolean furniturePaneVisible = false;

    private CanvasController canvasController;
    private ToolBarController toolBarController;
    private MainController mainController;

    public MainWindow(MainController mainController) {
        this.mainController = mainController;
    }

    @Override
    public void start(Stage primaryStage) {
        MenuController menuController = new MenuController(primaryStage, mainController);

        canvasPane = new CanvasPane();
        ScrollPane scrollPane = new ScrollPane(canvasPane);
        scrollPane.setPannable(false);
        canvasPane.setScrollPane(scrollPane);

        toolBarPane = new ToolBarPane();
        furnitureObjectPane = new FurnitureObjectPane();

        menuOverlay = new MenuOverlay(menuController);
        menuOverlay.setCanvasPane(canvasPane);

        canvasController = new CanvasController(canvasPane, mainController);

        toolBarController = new ToolBarController(
                toolBarPane,
                canvasController::setTool,
                null,
                this::toggleFurniturePane, canvasController, mainController);

        //canvasController.setToolBarController(toolBarController);
        mainController.setControllers(canvasController, toolBarController);

        root = new BorderPane();
        VBox topArea = new VBox(menuOverlay);
        root.setTop(topArea);
        root.setLeft(toolBarPane);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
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
