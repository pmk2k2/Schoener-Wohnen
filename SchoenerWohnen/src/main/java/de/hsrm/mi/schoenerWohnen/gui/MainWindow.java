package de.hsrm.mi.schoenerWohnen.gui;

import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainWindow extends Application{

    private MenuOverlay menuOverlay;
    private ToolBarPane toolBarPane;
    private FurnitureObjectPane furnitureObjectPane;
    BorderPane root;


    @Override
    public void start(Stage primaryStage){
        menuOverlay = new MenuOverlay();
        toolBarPane = new ToolBarPane();
        VBox now = new VBox(menuOverlay, toolBarPane);
        Scene scene = new Scene(now,1200, 800);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
