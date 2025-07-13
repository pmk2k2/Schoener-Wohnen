package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class AddFloorCommand implements Command {
    private final ProjectService svc;
    private final Floor floor;

    public AddFloorCommand(ProjectService svc, Floor floor) {
        this.svc = Objects.requireNonNull(svc);
        this.floor = Objects.requireNonNull(floor);
    }

    @Override
    public void execute() {
        svc.getCurrentProject().addFloor(floor);
    }

    @Override
    public void undo() {
        svc.getCurrentProject().getFloors().remove(floor);
    }

    @Override
    public void redo() {
        execute();
    }
}