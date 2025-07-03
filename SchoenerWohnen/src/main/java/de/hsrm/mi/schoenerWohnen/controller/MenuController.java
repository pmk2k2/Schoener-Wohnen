package de.hsrm.mi.schoenerWohnen.controller;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MenuController {

    private final Stage ownerStage;
    private MainController mainController;

    public MenuController(Stage ownerStage, MainController mainController) {
        this.ownerStage = ownerStage;
        this.mainController = mainController;
    }

    public void onNewProject() {
        mainController.getProjectService().createNewProject(null);
        System.out.println("new project");
    }

    public void onSave() {
        mainController.getProjectService().save();
        System.out.println("save");
    }

    public void onOpen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Projekt öffnen");
        var file = chooser.showOpenDialog(ownerStage);
        if (file != null) {
            mainController.getProjectService().load(file.getAbsolutePath());
        }
    }

    public void onUndo() {
        mainController.undo();
    }

    public void onRedo() {
        mainController.redo();
    }
}
