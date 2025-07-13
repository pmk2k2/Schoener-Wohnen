package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class AddRoomCommand implements Command {

    private final ProjectService svc;
    private final Room          room;
    private final Floor         hostFloor;

    public AddRoomCommand(ProjectService svc, Room room, Floor floor) {
        this.svc       = Objects.requireNonNull(svc);
        this.room      = Objects.requireNonNull(room);
        this.hostFloor = floor;
    }

    @Override public void execute() {
        svc.commitRoom(room, hostFloor);
    }
    @Override public void undo() {
        svc.removeRoom(room);
    }
    @Override public void redo() {
        execute();
    }
}
