package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class RotateFurnitureCommand implements Command {

    private final ProjectService ps;
    private final FurnitureObject fo;
    private final float  oldRot, newRot;
    private final float    oldBreite, oldLaenge;
    private final float    newBreite, newLaenge;
    private final Coordinate oldPos, newPos;

    public RotateFurnitureCommand(ProjectService ps,
                                  FurnitureObject fo,
                                  float oldRot, float newRot,
                                  float oldBreite, float oldLaenge,
                                  float newBreite, float newLaenge,
                                  Coordinate oldPos, Coordinate newPos) {
        this.ps = ps;
        this.fo = fo;
        this.oldRot = oldRot;   this.newRot = newRot;
        this.oldBreite = oldBreite; this.oldLaenge = oldLaenge;
        this.newBreite = newBreite; this.newLaenge = newLaenge;
        this.newPos = newPos;   this.oldPos = oldPos;
    }

    @Override public void execute() {
        fo.setRotation(newRot);
        fo.setBreite(newLaenge);   // weil vorher vertauscht
        fo.setLaenge(newBreite);
        fo.setPosition(newPos);
    }
    @Override public void undo() {
        fo.setRotation(oldRot);
        fo.setBreite(oldBreite);
        fo.setLaenge(oldLaenge);
        fo.setPosition(oldPos);
    }

    @Override
    public void redo() {
        execute();
    }
}
