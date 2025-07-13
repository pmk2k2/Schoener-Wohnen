package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveFurnitureCommand implements Command {
    private final ProjectService service;
    private final PlanObject furniture;

    public RemoveFurnitureCommand(ProjectService service, PlanObject furniture) {
        this.service = service;
        this.furniture = furniture;
    }

    @Override
    public void execute() {
        service.getCurrentProject().getPlanObjects().remove(furniture);
    }

    @Override
    public void undo() {
        service.getCurrentProject().getPlanObjects().add(furniture);
    }

    @Override
    public void redo() {
        execute();
    }
}
