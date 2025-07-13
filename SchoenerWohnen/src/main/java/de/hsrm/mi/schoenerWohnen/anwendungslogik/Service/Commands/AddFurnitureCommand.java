package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class AddFurnitureCommand implements Command {
    private final Project prj;
    private final PlanObject furn;
    private final Room room;

    public AddFurnitureCommand(ProjectService svc, PlanObject f, Room r) {
        this.prj  = svc.getCurrentProject();
        this.furn = f;
        this.room = r;
    }

    @Override public void execute() { prj.addPlanObject(furn, room); }
    @Override public void undo()    { prj.removePlanObject(furn, room); }
    @Override public void redo()    { execute(); }
}