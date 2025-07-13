package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveRoomCommand implements Command {
  private final ProjectService svc;
  private final Floor floor;
  private final Room room;

  public RemoveRoomCommand(ProjectService svc, Floor floor, Room room) {
    this.svc = Objects.requireNonNull(svc);
    this.floor = Objects.requireNonNull(floor);
    this.room = Objects.requireNonNull(room);
  }

  @Override
  public void execute() {
    svc.removeRoom(floor, room);
  }

  @Override
  public void undo() {
    svc.commitRoom(floor, room);
  }

  @Override
  public void redo() {
    execute();
  }
}
