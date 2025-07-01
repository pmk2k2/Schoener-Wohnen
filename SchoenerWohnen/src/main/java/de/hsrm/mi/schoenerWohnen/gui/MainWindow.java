package de.hsrm.mi.schoenerWohnen.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainWindow extends Application{

    private MenuOverlay menuOverlay;
    private ToolBarPane toolBarPane;
    private FurnitureObjectPane furnitureObjectPane;
    BorderPane root;
    private boolean furniturePaneVisible = false;



    @Override
    public void start(Stage primaryStage){
        menuOverlay = new MenuOverlay();
        toolBarPane = new ToolBarPane();
        furnitureObjectPane = new FurnitureObjectPane();

        // BorderPane statt VBox
        root = new BorderPane();
        VBox topArea = new VBox(menuOverlay);
        root.setTop(topArea);
        root.setLeft(toolBarPane);

        

        toolBarPane.setFurniturePaneToggleHandler(() -> {
            if (furniturePaneVisible) {
                root.setRight(null); 
            } else {
                root.setRight(furnitureObjectPane); 
            }
            furniturePaneVisible = !furniturePaneVisible;
        });

        Scene scene = new Scene(root, 1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
