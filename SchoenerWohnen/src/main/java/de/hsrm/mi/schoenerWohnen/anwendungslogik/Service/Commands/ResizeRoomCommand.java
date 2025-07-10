package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class ResizeRoomCommand implements Command {

    private final Room room;
    private final double oldLeft, oldTop, oldRight, oldBottom;
    private final double newLeft, newTop, newRight, newBottom;

    public ResizeRoomCommand(ProjectService svc,
                             Room room,
                             double oldLeft,   double oldTop,
                             double oldRight,  double oldBottom) {
        this.room      = Objects.requireNonNull(room, "Room must not be null");
        this.oldLeft   = oldLeft;
        this.oldTop    = oldTop;
        this.oldRight  = oldRight;
        this.oldBottom = oldBottom;
        this.newLeft   = room.getLeft();
        this.newTop    = room.getTop();
        this.newRight  = room.getRight();
        this.newBottom = room.getBottom();
    }

    @Override
    public void execute() {
    }

    @Override
    public void undo() {
        room.resize(oldLeft, oldTop, oldRight, oldBottom);
    }

    @Override
    public void redo() {
        room.resize(newLeft, newTop, newRight, newBottom);
    }
}
