package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Nullable;

public class Project {
    private long id;
    private String name;
    private final List<Room> rooms;
    private final List<Wall> walls;
    private final List<Floor> floors;

    private transient Path filePath;

    public Project(String name) {
        this.id = System.currentTimeMillis();
        this.name = name;
        this.floors = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.walls = new ArrayList<>();
    }

    public List<PlanObject> getPlanObjects() {
        return floors.stream()
                    .flatMap(f -> f.getFurnitureObjects().stream())
                    .map(po -> (PlanObject) po)
                    .toList();
    }

    public void addPlanObject(PlanObject o, Room room) {
        Objects.requireNonNull(o);
        Objects.requireNonNull(room);
        o.setRoomId(room.getId());
        room.addPlanObject(o);          
    }

    public void removePlanObject(PlanObject o, Room room) {
        Objects.requireNonNull(o);
        Objects.requireNonNull(room);
        room.removePlanObject(o);
        o.setRoomId(null);
    }






    public List<Wall> getWalls() {
        return walls;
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
        List<Room> all = new ArrayList<>(rooms);
        if (!floors.isEmpty()) floors.forEach(fl -> all.addAll(fl.getRooms()));
        return all;
    }


    public void addRoom(Room room, @Nullable Floor floor) {
        if (floor == null) {
            rooms.add(room);               // nur hier hinein
        } else {
            floor.addRoom(room);           // ⇢ Etage
            rooms.remove(room);            // ⟵ sicherstellen, dass es NICHT doppelt ist
        }
    }


    public void removeRoom(Room room) {

        if (rooms.remove(room)) {
            walls.removeAll(room.getWalls());
            return;
        }

        Floor container = floors.stream()
                            .filter(fl -> fl.getRooms().remove(room))
                            .findFirst()
                            .orElse(null);

        if (container != null) {
            walls.removeAll(room.getWalls());
        }
    }




    public List<RuleViolation> validate() {
        return new ArrayList<>();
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

    public List<FurnitureObject> getFurnitureInRoom(Room room) {
        return room.getFurnitureObjects().stream()
            .filter(f -> room.getId().equals(f.getRoomId()))
            .collect(Collectors.toList());
    }
}