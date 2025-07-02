package de.hsrm.mi.schoenerWohnen.controller;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.CommandManager;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class MainController {

    private final ProjectService projectService;
    private final CommandManager commandManager;

    public MainController() {
        this.projectService = new ProjectService();
        this.commandManager = new CommandManager();
    }

    public ProjectService getProjectService() {
        return projectService;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public Project getAktuellesProjekt() {
        return projectService.getCurrentProject();
    }

    public void execute(Command command) {
        commandManager.executeCommand(command);
    }

    public void undo() {
        commandManager.undo();
    }

    public void redo() {
        commandManager.redo();
    }

}
