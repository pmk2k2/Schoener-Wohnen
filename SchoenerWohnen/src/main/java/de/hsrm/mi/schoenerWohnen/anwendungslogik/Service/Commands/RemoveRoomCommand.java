package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveRoomCommand implements Command {

    private final ProjectService svc;
    private final Room          room;
    private final Floor         formerFloor;

    public RemoveRoomCommand(ProjectService svc, Room room) {
        this.svc         = Objects.requireNonNull(svc);
        this.room        = Objects.requireNonNull(room);

        this.formerFloor = svc.getCurrentProject().getFloors().stream()
                              .filter(f -> f.getRooms().contains(room))
                              .findFirst()
                              .orElse(null);
    }

    @Override public void execute() { svc.removeRoom(room);}
    @Override public void undo() { svc.commitRoom(room, formerFloor); }
    @Override public void redo() { execute(); }
}
