package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RemoveFurnitureCommand implements Command {

    private final Project   project;
    private final PlanObject furniture;
    private final Room       hostRoom;

    public RemoveFurnitureCommand(ProjectService svc, PlanObject obj) {
        Objects.requireNonNull(svc);
        this.project   = svc.getCurrentProject();
        this.furniture = Objects.requireNonNull(obj);

        this.hostRoom =  project.getRooms().stream()
                                .filter(r -> r.getId().equals(obj.getRoomId()))
                                .findFirst()
                                .orElse(null);
    }

    @Override public void execute() {
        project.removePlanObject(furniture, hostRoom);
    }

    @Override public void undo() {
        project.addPlanObject(furniture, hostRoom);
    }

    @Override public void redo() {
        execute();
    }
}