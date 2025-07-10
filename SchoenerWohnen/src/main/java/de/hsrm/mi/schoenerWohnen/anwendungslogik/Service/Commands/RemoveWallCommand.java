package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveWallCommand implements Command{

    private final ProjectService svc;
    private final Wall wall;

    public RemoveWallCommand(ProjectService svc, Wall wall) {
      this.svc = Objects.requireNonNull(svc);
      this.wall = Objects.requireNonNull(wall);
    }

    @Override public void execute() {
      svc.removeWall(wall);
    }
    @Override public void undo() {
      svc.commitWall(wall);
    }
    @Override public void redo() {
      execute();
    }
    
}
