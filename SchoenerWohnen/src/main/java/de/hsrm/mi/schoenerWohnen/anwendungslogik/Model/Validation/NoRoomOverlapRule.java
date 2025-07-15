package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;


/**
 * Regel zur Vermeidung von Raumüberschneidungen innerhalb derselben Etage
 * oder unter nicht zugewiesenen (bodenlosen) Räumen.
 * <p>
 * Zwei Räume gelten als überlappend, wenn sich ihre Umrisse (Bounding Boxes)
 * unter Berücksichtigung einer Toleranz schneiden.
 */
public class NoRoomOverlapRule implements Rule {


    /** Minimale Differenz, unterhalb derer Räume noch als getrennt gelten. */
    private static final double TOLERANCE = 2.0;


    /**
     * Führt die Regelprüfung für alle Räume im Projekt durch.
     * <p>
     * Es wird sowohl innerhalb einzelner Etagen als auch bei nicht zugewiesenen Räumen
     * geprüft, ob sich zwei Räume überlappen.
     *
     * @param project Das zu prüfende Projekt
     * @return Liste aller Regelverletzungen (Raum-Überlappungen)
     */
    @Override
    public List<RuleViolation> validate(Project project) {
        List<RuleViolation> violations = new ArrayList<>();

        // 1. Alle Etagen separat prüfen
        for (Floor floor : project.getFloors()) {
            List<Room> rooms = floor.getRooms();
            for (int i = 0; i < rooms.size(); i++) {
                for (int j = i + 1; j < rooms.size(); j++) {
                    Room r1 = rooms.get(i);
                    Room r2 = rooms.get(j);
                    if (overlaps(r1, r2)) {
                        String msg = "Raum überlappt mit anderem Raum auf " + floor.getName();
                        violations.add(new RuleViolation(msg, r1, r2));
                    }
                }
            }
        }

        if (project.getFloors().isEmpty()) {
            List<Room> orphanRooms = project.getRooms();
            for (int i = 0; i < orphanRooms.size(); i++) {
                for (int j = i + 1; j < orphanRooms.size(); j++) {
                    Room r1 = orphanRooms.get(i);
                    Room r2 = orphanRooms.get(j);
                    if (overlaps(r1, r2)) {
                        String msg = "Raum überlappt mit anderem (nicht zugewiesenem) Raum";
                        violations.add(new RuleViolation(msg, r1, r2));
                    }
                }
            }
        }

        return violations;
    }


    /**
     * Prüft, ob sich zwei Räume in ihrer Fläche überlappen.
     *
     * @param r1 Erster Raum
     * @param r2 Zweiter Raum
     * @return {@code true}, wenn sich die Räume überschneiden
     */
    private boolean overlaps(Room r1, Room r2) {
        return r1.getLeft()   < r2.getRight()  - TOLERANCE &&
               r1.getRight()  > r2.getLeft()   + TOLERANCE &&
               r1.getTop()    < r2.getBottom() - TOLERANCE &&
               r1.getBottom() > r2.getTop()    + TOLERANCE;
    }
}
