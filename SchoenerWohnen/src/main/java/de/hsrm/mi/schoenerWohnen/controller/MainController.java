package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;
import javafx.scene.control.Alert;

public class MainController {

    private final ProjectService projectService;
    private CanvasController canvasController;

    public MainController() {
        this.projectService = new ProjectService();
    }


    public void createNewProject(String name) {
        projectService.createNewProject(name);
    }

    public void saveProject() {
        projectService.save();
    }

    public void loadProject(String path) {
        projectService.load(path);
    }


    public List<RuleViolation> validateRoom(Room room) {
        return projectService.validateNewRoom(room);
    }

    public void commitRoom(Room room) {
        projectService.commitRoom(room);
    }

    public List<RuleViolation> removeRoom(Room room) {
        return projectService.removeRoom(room);

    }

    public void undo() {
        projectService.getCommandManager().undo();
    }

    public void redo() {
        projectService.getCommandManager().redo();
    }

    public void roomMoved(Room room)   { projectService.roomMoved(room); }

    public void roomResized(Room room) { projectService.roomResized(room); }


    public List<RuleViolation> validateWall(Wall wall) {
        return projectService.validateNewWall(wall);
    }


    public void commitWall(Wall wall) {
        projectService.commitWall(wall);
    }


    public List<RuleViolation> removeWall(Wall wall) {
        return projectService.removeWall(wall);
    }
    public void execute(Command command) {
        projectService.execute(command);
    }




    public void showViolations(List<RuleViolation> violations) {
        if (violations == null || violations.isEmpty()) return;

        String msg = violations.stream()
            .map(RuleViolation::getMessage)
            .collect(Collectors.joining("\n"));

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Regelverletzung");
        alert.setHeaderText("Ungültige Aktion");
        alert.setContentText(msg);
        alert.showAndWait();

    }

    public void refreshView() {
        if (canvasController != null && getCurrentProject() != null) {
            canvasController.setProject(getCurrentProject());
        }
    }


    public void setCanvasController(CanvasController canvasController) {
        this.canvasController = canvasController;
    }


    public Project getCurrentProject() {
        return projectService.getCurrentProject();
    }


    public ProjectService getProjectService() {
       return projectService;
    }
}
