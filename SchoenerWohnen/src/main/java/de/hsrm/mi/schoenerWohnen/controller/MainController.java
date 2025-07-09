package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;
import javafx.scene.control.Alert;

public class MainController {

    private final ProjectService projectService;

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


    public void undo() {
        projectService.undo();
    }

    public void redo() {
        projectService.redo();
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
}
