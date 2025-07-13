package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveFloorCommand implements Command{
    private final ProjectService svc;
    private final Floor floor;

    public RemoveFloorCommand(ProjectService svc, Floor floor) {
      this.svc = Objects.requireNonNull(svc);
      this.floor = Objects.requireNonNull(floor);
    }

    @Override public void execute() {
      svc.removeFloor(floor);
    }
    @Override public void undo() {
      svc.commitFloor(floor);
    }
    @Override public void redo() {
      execute();
    }
}

