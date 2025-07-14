package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleEngine;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.persistence.FileProjectRepository;
import de.hsrm.mi.schoenerWohnen.persistence.ProjectRepository;

public class ProjectService {

    private final ProjectRepository repo;
    private final RuleEngine ruleEngine;
    private CommandManager cmdMgr;
    private Project currentProject;

    public ProjectService() {
        this.repo = new FileProjectRepository();
        this.ruleEngine = new RuleEngine();
        this.cmdMgr = new CommandManager(20);
    }

    public CommandManager getCommandManager() {
        return cmdMgr;
    }

    public void createNewProject(String name) {
        currentProject = new Project(name);
        if (cmdMgr != null) cmdMgr.clearAll();
        this.currentProject = new Project(name);
        this.cmdMgr = new CommandManager(20);
    }

    public Project getCurrentProject() {
        return currentProject;
    }

    public void save() {
        if (currentProject != null) {
            Path path = currentProject.getFilePath();

            if (path == null) {
                path = Path.of("saves", currentProject.getName() + ".json");
                currentProject.setFilePath(path);
            }

            repo.save(currentProject, path);
            System.out.println("Projekt gespeichert: " + path.toAbsolutePath());
        } else {
            System.out.println("currentProject=0");
        }
    }

    public void saveToPath(Path path) {
        if (currentProject != null) {
            currentProject.setFilePath(path);
            repo.save(currentProject, path);
            System.out.println("Projekt gespeichert unter: " + path.toAbsolutePath());
        } else {
            System.out.println("currentProject=0");
        }
        if (currentProject == null) return;
        path = Path.of("saves", currentProject.getName() + ".json");
        repo.save(currentProject, path);
    }

    public void load(String pathString) {
        Optional<Project> result = repo.load(Path.of(pathString));
        result.ifPresent(p -> currentProject = p);
    }

    public List<RuleViolation> validate() {
        return (currentProject != null) ? ruleEngine.validate(currentProject) : List.of();
    }
    

    public List<RuleViolation> validateNewRoom(Room room, @Nullable Floor floor) {

        boolean alreadyInside =
            getCurrentProject().getRooms().contains(room) ||
            getCurrentProject().getFloors().stream().anyMatch(f -> f.getRooms().contains(room));

        return simulateAddThenValidate(
            () -> {  if (!alreadyInside) {            // ► tentativ *hinzufügen*
                if (floor == null) {
                    currentProject.addRoom(room, floor);     // nur im Root-Pool
                } else {
                    floor.addRoom(room);              // *ausschließlich* in dieser Etage
                }} 
            },
            () -> {    if (!alreadyInside) {            // ► und wieder zurückrollen
                if (floor == null) {
                    currentProject.removeRoom(room);
                } else {
                    floor.removeRoom(room);
                }}
            });
    }

    public List<RuleViolation> validateNewWall(Wall wall) {
        return simulateAddThenValidate(() -> currentProject.getWalls().add(wall), () -> currentProject.getWalls().remove(wall));
    }

    public List<RuleViolation> validateFurniture(PlanObject obj) {

        if (currentProject == null) return List.of();

        Room host = findRoom(obj.getRoomId());
        if(host == null) {
            List<RuleViolation> v = new ArrayList<>();
             v.add(new RuleViolation("Möbel muss in einem Raum platziert sein", obj));
             return v;
        }


        boolean alreadyInside = host.getPlanObjects().contains(obj);

        return simulateAddThenValidate(
            () -> { if (!alreadyInside) host.addPlanObject(obj); },
            () -> { if (!alreadyInside) host.removePlanObject(obj); });
    }





    public List<RuleViolation> validateFloor(Floor floor) {
        return simulateAddThenValidate(() -> currentProject.getFloors().add(floor), () -> currentProject.getFloors().remove(floor));
    }

    private List<RuleViolation> simulateAddThenValidate(Runnable addAction, Runnable removeAction) {
        if (currentProject == null) return List.of();
        addAction.run();
        List<RuleViolation> result = ruleEngine.validate(currentProject);
        removeAction.run();
        return result;
    }




    public void commitRoom(Room room, @Nullable Floor toFloor) {
        if (currentProject == null) return;
        currentProject.addRoom(room, toFloor);
    }

    public void commitWall(Wall wall) {
        if (currentProject != null) currentProject.addWall(wall);
    }

    public void commitFloor(Floor floor) {
        if (currentProject != null) currentProject.addFloor(floor);
    }


    
    public List<RuleViolation> removeRoom(Room r) {
        return safelyExecute(() -> currentProject.removeRoom(r));
    }

    public List<RuleViolation> removeWall(Wall w) {
        return safelyExecute(() -> currentProject.removeWall(w));
    }

    public List<RuleViolation> removeFloor(Floor floor) {
        return safelyExecute(() -> currentProject.removeFloor(floor));
    }


    /*public void commitPlanObject(PlanObject obj, Room room) {
        if (currentProject == null || room == null) return;
        room.addPlanObject(obj);                     // ← объект попадает ТОЛЬКО в комнату
    }

    public void commitFurniture(PlanObject obj) {
        Room r = findRoom(obj.getRoomId());
        commitPlanObject(obj, r);
    }

    public List<RuleViolation> removePlanObject(PlanObject obj) {
        if (currentProject == null) return List.of();

        Room host = findRoom(obj.getRoomId());
        return safelyExecute(() -> {
            if (host != null) host.removePlanObject(obj);
        });
    }

    public List<RuleViolation> removePlanObjekte(PlanObject obj) {
        return removePlanObject(obj);
    }*/




    private List<RuleViolation> safelyExecute(Runnable action) {
        if (currentProject == null) return List.of();
        action.run();
        return ruleEngine.validate(currentProject);
    }


    public void undo() {
        if (cmdMgr != null) cmdMgr.undo();
    }

    public void redo() {
        if (cmdMgr != null) cmdMgr.redo();
    }
    
    public void execute(Command command) {
        cmdMgr.executeCommand(command);
    }

    private @Nullable Room findRoom(UUID roomId) {
        if (roomId == null || currentProject == null) return null;

        Room r = currentProject.getRooms().stream()
                    .filter(room -> room.getId().equals(roomId))
                    .findFirst()
                    .orElse(null);
        if (r != null) return r;

        return currentProject.getFloors().stream()
                .flatMap(f -> f.getRooms().stream())
                .filter(room -> room.getId().equals(roomId))
                .findFirst()
                .orElse(null);
    }



    
    /*public List<WallObject> getWallObjectsOnWall(Wall wall) {
            return getWallObjects().stream()
                .filter(w -> wall.getId().equals(w.getWallId()))
                .collect(Collectors.toList());
        }

    private List<WallObject> getWallObjects() {
        if (currentProject == null) return List.of();
        return currentProject.getFloors().stream()
                .flatMap(f -> f.getRooms().stream())
                .flatMap(r -> r.getWallObjects().stream())
                .toList();
    }*/

    
}
