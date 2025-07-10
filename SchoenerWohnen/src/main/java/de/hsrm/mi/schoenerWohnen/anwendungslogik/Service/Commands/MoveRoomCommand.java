package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

/**
 * Command to move a Room by a given delta (dx, dy).
 */
public class MoveRoomCommand implements Command {

    private final Room room;
    private final double dx;
    private final double dy;

    public MoveRoomCommand(ProjectService svc, Room room, double dx, double dy) {
        this.room = Objects.requireNonNull(room, "Room must not be null");
        this.dx  = dx;
        this.dy  = dy;
    }

    @Override
    public void execute() {
    }

    @Override
    public void undo() {
        room.move(-dx, -dy);
    }

    @Override
    public void redo() {
        room.move(dx, dy);
    }
}