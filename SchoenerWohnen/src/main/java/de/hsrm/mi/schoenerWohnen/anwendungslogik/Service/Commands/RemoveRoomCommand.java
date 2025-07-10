package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveRoomCommand implements Command {
    private final ProjectService svc;
    private final Room room;

    public RemoveRoomCommand(ProjectService svc, Room room) {
      this.svc = Objects.requireNonNull(svc);
      this.room = Objects.requireNonNull(room);
    }

    @Override public void execute() {
      svc.removeRoom(room);
    }
    @Override public void undo() {
      svc.commitRoom(room);
    }
    @Override public void redo() {
      execute();
    }
}
