package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

/**
 * Verschiebt ein Möbelstück; unterstützt undo/redo.
 */
public class MoveFurnitureCommand implements Command {

    private final FurnitureObject furniture;
    private final Coordinate      from;
    private final Coordinate      to;

    public MoveFurnitureCommand(ProjectService  projectService,
                                FurnitureObject furniture,
                                int oldX, int oldY,
                                int newX, int newY) {
        this.furniture      = furniture;
        this.from           = new Coordinate(oldX, oldY);
        this.to             = new Coordinate(newX,  newY);
    }

    @Override public void execute() {}
    @Override public void undo()    { furniture.setPosition(from); }

    @Override
    public void redo() {
        furniture.setPosition(to);
    }

    /* optional redo() → einfach again execute() */
}
