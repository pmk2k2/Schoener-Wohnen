package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveRoomCascadeCommand implements Command {

    private final ProjectService svc;
    private final Room           room;
    private final Floor          parentFloor;
    private final List<PlanObject> removedObjects = new ArrayList<>();

    public RemoveRoomCascadeCommand(ProjectService svc, Room room) {
        this.svc  = Objects.requireNonNull(svc);
        this.room = Objects.requireNonNull(room);
        this.parentFloor = svc.getCurrentProject()
                              .getFloors()
                              .stream()
                              .filter(fl -> fl.getRooms().contains(room))
                              .findFirst()
                              .orElse(null);
        removedObjects.addAll(room.getPlanObjects());
    }

    @Override public void execute() {
        // 1) Möbel entfernen
        for (PlanObject po : removedObjects) {
            room.removePlanObject(po);
        }
        // 2) Raum entfernen
        if (parentFloor != null) parentFloor.removeRoom(room);
        svc.getCurrentProject().removeRoom(room);
    }

    /* ---------- rückgängig ---------------------------------------------- */
    @Override public void undo() {
        Floor floor = svc.getCurrentProject()
                            .getFloors()
                            .stream()
                            .filter(f -> f.getRooms().contains(room))
                            .findFirst()
                            .orElse(null);
        // 1) Raum zurück
        svc.getCurrentProject().addRoom(room, floor);         // global
        if (parentFloor != null) parentFloor.addRoom(room);

        // 2) Möbel wieder in den Raum
        for (PlanObject po : removedObjects) {
            room.addPlanObject(po);
        }
    }

    /* ---------- redo ----------------------------------------------------- */
    @Override public void redo() { execute(); }
}
