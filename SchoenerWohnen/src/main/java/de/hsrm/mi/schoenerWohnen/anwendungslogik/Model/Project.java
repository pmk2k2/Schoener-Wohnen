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
    private final List<Floor> floors;
    private final List<Room> rooms;
    private final List<Wall> walls;
    private final List<PlanObject> planObjects = new ArrayList<>();

    private transient Path filePath;

    public Project(String name) {
        this.id = System.currentTimeMillis();
        this.name = name;
        this.floors = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.walls = new ArrayList<>();
    }

    public List<PlanObject> getPlanObjects() {
        return planObjects;
    }

    public List<Wall> getWalls() {
        return floors.stream()
                .flatMap(f -> f.getWalls().stream())
                .collect(Collectors.toList());
    }

    public void addWall(Wall wall) {
        walls.add(wall);
    }

    public void removeWall(Wall wall) {
        walls.remove(wall);
    }

    public void addFloor(Floor floor) {
        floors.add(floor);
    }

    public void removeFloor(Floor floor) {
        floors.remove(floor);
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public List<Room> getRooms() {
        return floors.stream()
                .flatMap(f -> f.getRooms().stream())
                .collect(Collectors.toList());
    }

    public void addRoom(Room room) {
        rooms.add(room); // einfach übernehmen
        walls.addAll(room.getWalls()); // ihre Wände werden _eigenständig_
    }

    public void removeRoom(Room room) {
        rooms.remove(room);

        for (Wall wall : room.getWalls()) {
            if (!isWallUsedByOtherRooms(wall)) {
                walls.remove(wall);
            }
        }
    }

    private boolean isWallUsedByOtherRooms(Wall wall) {
        for (Room r : rooms) {
            if (r.getWalls().contains(wall))
                return true;
        }
        return false;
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
        return 0;
    }

    public List<FurnitureObject> getFurnitureObjects() {
        return floors.stream()
                .flatMap(f -> f.getFurnitureObjects().stream())
                .collect(Collectors.toList());
    }

    public List<WallObject> getWallObjects() {
        List<WallObject> result = new ArrayList<>();
        for (PlanObject obj : planObjects) {
            if (obj instanceof WallObject) {
                result.add((WallObject) obj);
            }
        }
        return result;
    }

}
