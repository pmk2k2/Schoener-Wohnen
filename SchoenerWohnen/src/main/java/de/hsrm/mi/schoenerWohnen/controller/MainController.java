package de.hsrm.mi.schoenerWohnen.controller;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.CommandManager;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;

public class MainController {

    private final ProjectService projectService;
    private CanvasPane canvasPane;

    public MainController() {
        this.projectService = new ProjectService();
    }

    public ProjectService getProjectService() {
        return projectService;
    }

    public void undo() {
        getProjectService().getCommandManager().undo();
    }

    public void redo() {
        getProjectService().getCommandManager().redo();
    }

    public void setCanvasPane(CanvasPane canvas) {
        this.canvasPane = canvas;
    }

    public void refreshView() {
        if (canvasPane != null && getProjectService().getCurrentProject() != null) {
            canvasPane.setProject(getProjectService().getCurrentProject());
        }
    }

}
