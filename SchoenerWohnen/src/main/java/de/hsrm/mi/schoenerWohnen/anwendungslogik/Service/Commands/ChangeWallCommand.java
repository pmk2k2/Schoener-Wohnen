package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class ChangeWallCommand implements Command {
    private final Wall wall;
    private final double oldStartX, oldStartY, oldEndX, oldEndY;
    private final double newStartX, newStartY, newEndX, newEndY;

    public ChangeWallCommand(ProjectService svc,
                           Wall wall,
                           double oldStartX, double oldStartY,
                           double oldEndX,   double oldEndY) {
        this.wall = Objects.requireNonNull(wall, "Wall must not be null");
        this.oldStartX = oldStartX;
        this.oldStartY = oldStartY;
        this.oldEndX   = oldEndX;
        this.oldEndY   = oldEndY;
        this.newStartX = wall.getStartX();
        this.newStartY = wall.getStartY();
        this.newEndX   = wall.getEndX();
        this.newEndY   = wall.getEndY();
    }

    @Override
    public void execute() {
    }

    @Override
    public void undo() {
        wall.update(oldStartX, oldStartY, oldEndX, oldEndY);
    }

    @Override
    public void redo() {
        wall.update(newStartX, newStartY, newEndX, newEndY);
    }
}
