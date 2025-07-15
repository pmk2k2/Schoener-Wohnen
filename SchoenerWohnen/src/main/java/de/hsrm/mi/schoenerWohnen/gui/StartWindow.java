package de.hsrm.mi.schoenerWohnen.gui;

import java.io.File;

import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class StartWindow extends Application {

    private final MainController mainController = new MainController();

    @Override
    public void start(Stage primaryStage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        Image logoImage = new Image(getClass().getResourceAsStream("/img/Logo.png"));
        ImageView logoView = new ImageView(logoImage);
        logoView.setFitWidth(600);
        logoView.setPreserveRatio(true);

        Button btnNewProject = new Button("Neues Projekt");
        btnNewProject.getStyleClass().add("start-button");
        Button btnOpen = new Button("Open");
        btnOpen.getStyleClass().add("start-button");

        btnNewProject.setOnAction(e -> {
            mainController.createNewProject("New Project");

            MainWindow mw = new MainWindow(mainController);
            try {
                mw.start(new Stage());
                mainController.refreshView();
                primaryStage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        btnOpen.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Projekt öffnen");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Projektdateien", "*.json"));
            File file = chooser.showOpenDialog(primaryStage);
            if (file != null) {
                mainController.loadProject(file.getAbsolutePath());

                MainWindow mw = new MainWindow(mainController);
                try {
                    mw.start(new Stage());
                    mainController.refreshView();
                    primaryStage.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        root.getChildren().addAll(logoView, btnNewProject, btnOpen);

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Projekt Start");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
