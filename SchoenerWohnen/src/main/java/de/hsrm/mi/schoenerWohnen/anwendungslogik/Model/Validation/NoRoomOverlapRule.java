package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;

public class NoRoomOverlapRule implements Rule {

    private static final double TOLERANCE = 2.0;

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

    private boolean overlaps(Room r1, Room r2) {
        return r1.getLeft()   < r2.getRight()  - TOLERANCE &&
               r1.getRight()  > r2.getLeft()   + TOLERANCE &&
               r1.getTop()    < r2.getBottom() - TOLERANCE &&
               r1.getBottom() > r2.getTop()    + TOLERANCE;
    }
}
