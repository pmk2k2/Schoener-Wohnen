package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class AddWallCommand implements Command {
    private final ProjectService svc;
    private final Floor floor;
    private final Wall wall;

    public AddWallCommand(ProjectService svc, Floor floor, Wall wall) {
        this.svc = Objects.requireNonNull(svc);
        this.floor = Objects.requireNonNull(floor);
        this.wall = Objects.requireNonNull(wall);
    }

    @Override
    public void execute() {
        svc.commitWall(floor, wall);
    }

    @Override
    public void undo() {
        svc.removeWall(floor, wall);
    }

    @Override
    public void redo() {
        execute();
    }
}
