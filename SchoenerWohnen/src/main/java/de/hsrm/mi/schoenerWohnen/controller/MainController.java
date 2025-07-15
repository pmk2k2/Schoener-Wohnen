package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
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
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveFloorCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveFurnitureCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveRoomCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveWallCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;
import javafx.scene.control.Alert;

public class MainController {

    private final ProjectService projectService;
    private CanvasController canvasController;
    private ToolBarController toolBarController;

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
        refreshView();

        if (!getCurrentProject().getFloors().isEmpty() && canvasController != null) {
        canvasController.showFloor(0);
        }
    }




    public List<RuleViolation> validateRoom(Room room, Floor target) {
        return projectService.validateNewRoom(room, target);
    }

    public void commitRoom(Room room, Floor targetFloor) {
        execute(new AddRoomCommand(projectService, room, targetFloor));
    }

    public void removeRoom(Room room) {
        execute(new RemoveRoomCommand(projectService, room));
    }



    


    public List<RuleViolation> validateWall(Wall wall) {
        return projectService.validateNewWall(wall);
    }


    public void commitWall(Wall wall) {
        execute(new AddWallCommand(projectService, wall));
    }


    public void removeWall(Wall wall) {
        execute(new RemoveWallCommand(projectService, wall));
    }






    public void commitFurniture(PlanObject furn, Room r) {
        execute(new AddFurnitureCommand(projectService, furn, r));
        
    }

    public void removePlanObjekte(PlanObject furn) {
        execute(new RemoveFurnitureCommand(projectService, furn));
    }

    public List<RuleViolation> validateFurniture(PlanObject object) {
        return projectService.validateFurniture(object);
    }



    public void commitFloor(Floor f) {
        execute(new AddFloorCommand(projectService, f));
        
    }

    public void removeFloor(Floor f) {
        execute(new RemoveFloorCommand(projectService, f));
    }

    /*public List<RuleViolation> validateFloor(Floor f) {
        return projectService.validateFloor(f);
    }*/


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
            if (!getCurrentProject().getFloors().isEmpty()) {
            canvasController.showFloor(
                Math.max(0, canvasController.getCurrentFloorIndex())
            );
            }
        }
        
    }


    public void setControllers(CanvasController canvasController,ToolBarController toolBarController) {
        this.canvasController = canvasController;
        this.toolBarController = toolBarController;

    }



    public Project getCurrentProject() {
        return projectService.getCurrentProject();
    }


    public ProjectService getProjectService() {
       return projectService;
    }


    public void refreshNode(PlanObject furniture) {
       canvasController.getCanvas().refreshNode(furniture);
    }


    /*public void placeWallObject(Type type) {
        canvasController.placeWallObject(type);
    }*/


    public void undo() {
        projectService.getCommandManager().undo();
        refreshView();
        
    }
    public void redo() {
        projectService.getCommandManager().redo();
        refreshView();
    }


    public ToolBarController getToolBarController() {
       return toolBarController;
    }


    public void refreshFloor() {
        if (canvasController != null && getCurrentProject() != null) {
            canvasController.showFloor(canvasController.getCurrentFloorIndex());
        }
    }

}
