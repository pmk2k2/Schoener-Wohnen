package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveFloorCommand implements Command{
    private final ProjectService svc;
    private final Floor floor;

    private final List<Room> rooms = new ArrayList<>();
    private final List<Wall> walls = new ArrayList<>();
    private final Map<Room, List<PlanObject>> roomObjects = new HashMap<>();

    public RemoveFloorCommand(ProjectService svc, Floor floor) {
        this.svc = Objects.requireNonNull(svc);
        this.floor = Objects.requireNonNull(floor);

        // Räume + Möbel vormerken
        for (Room r : floor.getRooms()) {
            rooms.add(r);
            roomObjects.put(r, new ArrayList<>(r.getPlanObjects()));
        }

        // Freistehende Wände vormerken
        walls.addAll(floor.getWalls());
    }

    @Override
    public void execute() {
        // 1) Räume + Möbel entfernen
        for (Room r : rooms) {
            for (PlanObject obj : roomObjects.get(r)) {
                r.removePlanObject(obj);
            }
            floor.removeRoom(r);
            svc.getCurrentProject().removeRoom(r);
        }

        // 2) Freistehende Wände entfernen
        for (Wall w : walls) {
            svc.removeWall(w);
        }

        // 3) Etage selbst entfernen
        svc.removeFloor(floor);
    }

    @Override
    public void undo() {
        // 1) Etage wieder hinzufügen
        svc.commitFloor(floor);

        // 2) Räume wieder hinzufügen
        for (Room r : rooms) {
            svc.getCurrentProject().addRoom(r, floor);
            floor.addRoom(r);
            for (PlanObject obj : roomObjects.get(r)) {
                r.addPlanObject(obj);
            }
        }

        // 3) Wände wieder hinzufügen
        for (Wall w : walls) {
            svc.commitWall(w);
        }
    }

    @Override
    public void redo() {
        execute();
    }
}
