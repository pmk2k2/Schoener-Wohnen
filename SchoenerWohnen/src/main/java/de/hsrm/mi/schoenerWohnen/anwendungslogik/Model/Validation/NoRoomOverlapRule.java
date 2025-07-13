package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;

public class NoRoomOverlapRule implements Rule {

    private static final double TOLERANCE = 2.0;

    @Override
    public List<RuleViolation> validate(Project project) {
        List<RuleViolation> violations = new ArrayList<>();

        /* 1) → alle Zimmer einsammeln und doppelte (gleiche UUID)
               entfernen                                       */
        Map<UUID, Room> allRooms = new LinkedHashMap<>();

        project.getRooms().forEach(r -> allRooms.put(r.getId(), r));

        project.getFloors().forEach(fl ->
            fl.getRooms().forEach(r -> allRooms.put(r.getId(), r))
        );

        /* 2) → Paarweise prüfen                                  */
        List<Room> rooms = new ArrayList<>(allRooms.values());

        for (int i = 0; i < rooms.size(); i++) {
            for (int j = i + 1; j < rooms.size(); j++) {

                Room r1 = rooms.get(i);
                Room r2 = rooms.get(j);

                if (overlaps(r1, r2)) {
                    String msg = "Raum überlappt mit anderem Raum";
                    violations.add(new RuleViolation(msg, r1, r2));
                }
            }
        }
        return violations;
    }

    /* ───────────────────────────────────────────────────────────── */

    private boolean overlaps(Room r1, Room r2) {
        return r1.getLeft()   < r2.getRight()  - TOLERANCE &&
               r1.getRight()  > r2.getLeft()   + TOLERANCE &&
               r1.getTop()    < r2.getBottom() - TOLERANCE &&
               r1.getBottom() > r2.getTop()    + TOLERANCE;
    }
}
