package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.NoFurnitureOverlapRule;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.NoRoomOverlapRule;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.NoWallOverlapRule;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;

public class Project {
    private long id;
    private String name;
    private final List<Floor> floors = new ArrayList<>();

    private transient Path filePath;

    public Project(String name) {
        this.id = System.currentTimeMillis();
        this.name = name;
    }

    public List<Room> getRooms() {
        return floors.stream()
                .flatMap(f -> f.getRooms().stream())
                .collect(Collectors.toList());
    }

    public List<Wall> getWalls() {
        return floors.stream()
                .flatMap(f -> f.getWalls().stream())
                .collect(Collectors.toList());
    }

    public List<FurnitureObject> getFurnitureObjects() {
        return floors.stream()
                .flatMap(f -> f.getFurnitureObjects().stream())
                .collect(Collectors.toList());
    }

    public List<WallObject> getWallObjects() {
        return getWallObjects().stream()
                .filter(obj -> obj instanceof WallObject)
                .map(obj -> (WallObject) obj)
                .collect(Collectors.toList());
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public void addFloor(Floor floor) {
        floors.add(floor);
    }

    public void removeFloor(Floor floor) {
        floors.remove(floor);
    }

    public List<RuleViolation> validate() {
        List<RuleViolation> violations = new ArrayList<>();
        violations.addAll(new NoRoomOverlapRule().validate(this));
        violations.addAll(new NoWallOverlapRule().validate(this));
        violations.addAll(new NoFurnitureOverlapRule().validate(this));
        return violations;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Path getFilePath() {
        return filePath;
    }

    public void setFilePath(Path filePath) {
        this.filePath = filePath;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double calculateArea() {
        // Optional: total area from rooms/floors
        return 0;
    }
}
