package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
    }

    public void setCommandManager(CommandManager manager) {
        this.cmdMgr = manager;
    }

    public CommandManager getCommandManager() {
        return cmdMgr;
    }

    public void createNewProject(String name) {
        currentProject = new Project(name);
        if (cmdMgr != null) cmdMgr.clearAll();
    }

    public Project getCurrentProject() {
        return currentProject;
    }

    public void save() {
        if (currentProject == null) return;
        Path path = Path.of("saves", currentProject.getName() + ".json");
        repo.save(currentProject, path);
    }

    public void load(String pathString) {
        Optional<Project> result = repo.load(Path.of(pathString));
        result.ifPresent(p -> currentProject = p);
    }

    public List<RuleViolation> validate() {
        return (currentProject != null) ? ruleEngine.validate(currentProject) : List.of();
    }

    public List<RuleViolation> validateNewRoom(Room room) {
        return simulateAddThenValidate(() -> currentProject.getRooms().add(room), () -> currentProject.getRooms().remove(room));
    }

    public List<RuleViolation> validateNewWall(Wall wall) {
        return simulateAddThenValidate(() -> currentProject.getWalls().add(wall), () -> currentProject.getWalls().remove(wall));
    }

    private List<RuleViolation> simulateAddThenValidate(Runnable addAction, Runnable removeAction) {
        if (currentProject == null) return List.of();
        addAction.run();
        List<RuleViolation> result = ruleEngine.validate(currentProject);
        removeAction.run();
        return result;
    }

    public void commitRoom(Room room) {
        if (currentProject != null) currentProject.addRoom(room);
    }

    public void commitWall(Wall wall) {
        if (currentProject != null) currentProject.getWalls().add(wall);
    }

    public List<RuleViolation> removeRoom(Room r) {
        return safelyExecute(() -> currentProject.removeRoom(r));
    }

    public List<RuleViolation> removeWall(Wall w) {
        return safelyExecute(() -> currentProject.getWalls().remove(w));
    }

    private List<RuleViolation> safelyExecute(Runnable action) {
        if (currentProject == null) return List.of();
        action.run();
        return ruleEngine.validate(currentProject);
    }

    public void roomMoved(Room moved) {
        // Keine automatische Wandverknüpfung mehr
    }

    public void roomResized(Room room) {
        if (currentProject == null) return;

        for (Wall wall : new ArrayList<>(room.getWalls())) {
            if (isShared(wall)) {
                Wall clone = wall.clone();
                replaceWallInRoom(room, wall, clone);
                currentProject.getWalls().add(clone);
                removeWallIfUnused(wall);
            }
        }
    }

    private void replaceWallInRoom(Room room, Wall oldWall, Wall newWall) {
        List<Wall> walls = room.getWalls();
        int index = walls.indexOf(oldWall);
        if (index >= 0) walls.set(index, newWall);
    }

    private boolean isShared(Wall wall) {
        return currentProject.getRooms().stream()
                .filter(r -> r.getWalls().contains(wall))
                .count() > 1;
    }

    private void removeWallIfUnused(Wall wall) {
        boolean used = currentProject.getRooms().stream()
                .anyMatch(r -> r.getWalls().contains(wall));
        if (!used) currentProject.getWalls().remove(wall);
    }

    public void undo() {
        if (cmdMgr != null) cmdMgr.undo();
    }

    public void redo() {
        if (cmdMgr != null) cmdMgr.redo();
    }
}
