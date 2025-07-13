package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddFloorCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddFurnitureCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddRoomCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddWallCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveRoomCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveWallCommand;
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

    public List<RuleViolation> validateProject() {
        return getCurrentProject().validate();
    }

    public void commitFloor(Floor floor) {
        execute(new AddFloorCommand(projectService, floor));
    }

    public void commitRoom(Floor floor, Room room) {
        execute(new AddRoomCommand(projectService, floor, room));
    }

    public void removeRoom(Floor floor, Room room) {
        execute(new RemoveRoomCommand(projectService, floor, room));
    }

    public void undo() {
        projectService.getCommandManager().undo();
        refreshView();

    }

    public void redo() {
        projectService.getCommandManager().redo();
        refreshView();
    }

    public void commitWall(Floor floor, Wall wall) {
        execute(new AddWallCommand(projectService, floor, wall));
    }

    public void removeWall(Floor floor, Wall wall) {
        execute(new RemoveWallCommand(projectService, floor, wall));
    }

    public void commitFurniture(Floor floor, FurnitureObject furniture) {
        execute(new AddFurnitureCommand(projectService, furniture, floor));
    }

    public void removeFurniture(FurnitureObject furniture) {
        Floor currentFloor = canvasController.getCurrentFloor();
        if (currentFloor != null) {
            currentFloor.getFurnitureObjects().remove(furniture);
        }
    }

    public void execute(Command command) {
        projectService.execute(command);
    }

    public void showViolations(List<RuleViolation> violations) {
        if (violations == null || violations.isEmpty())
            return;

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
