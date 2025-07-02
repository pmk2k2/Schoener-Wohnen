package de.hsrm.mi.schoenerWohnen.controller;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MenuController {

    private final ProjectService projectService;
    private final Stage ownerStage;

    public MenuController(ProjectService service, Stage ownerStage) {
        this.projectService = service;
        this.ownerStage = ownerStage;
    }

    public void onNewProject() {
        projectService.createNewProject("Neues Projekt");
    }

    public void onSave() {
        projectService.save();
    }

    public void onOpen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Projekt öffnen");
        var file = chooser.showOpenDialog(ownerStage);
        if (file != null) {
            projectService.load(file.getAbsolutePath());
        }
    }

    public void onUndo() {
        projectService.getCommandManager().undo();
    }

    public void onRedo() {
        projectService.getCommandManager().redo();
    }
}
