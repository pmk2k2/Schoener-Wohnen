package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.List;
import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class MoveRoomCommand implements Command {

    private final ProjectService projectService;
    private final Room room;
    private final double dx;
    private final double dy;

    public MoveRoomCommand(ProjectService svc, Room room, double dx, double dy) {
        this.projectService = Objects.requireNonNull(svc, "ProjectService must not be null");
        this.room = Objects.requireNonNull(room, "Room must not be null");
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void execute() {
        // leer, da die Bewegung bereits im Drag erfolgt ist
    }

    @Override
    public void undo() {
        shift(-dx, -dy);
    }

    @Override
    public void redo() {
        shift(dx, dy);
    }

    private void shift(double sx, double sy) {
        // Raum verschieben
        room.move(sx, sy);

        // Möbel im Raum verschieben
        List<FurnitureObject> furnitureList = 
            projectService.getCurrentProject().getFurnitureInRoom(room);

        for (FurnitureObject furniture : furnitureList) {
            Coordinate pos = furniture.getPosition();
            furniture.setPosition(new Coordinate(
                pos.getX() + (int) sx,
                pos.getY() + (int) sy
            ));
        }

        // KEIN UI/Controller-Zugriff hier!
    }
}