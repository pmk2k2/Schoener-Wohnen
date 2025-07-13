package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;

public class NoRoomOverlapRule implements Rule {

    @Override
    public List<RuleViolation> validate(Project project) {
        List<RuleViolation> violations = new ArrayList<>();

        for (Floor floor : project.getFloors()) {
            List<Room> rooms = floor.getRooms();
            for (int i = 0; i < rooms.size(); i++) {
                for (int j = i + 1; j < rooms.size(); j++) {
                    Room r1 = rooms.get(i);
                    Room r2 = rooms.get(j);

                    if (overlaps(r1, r2)) {
                        String msg = "Raum überlappt mit anderem Raum " + floor.getName();
                        violations.add(new RuleViolation(msg, r1, r2));
                    }
                }
            }
        }

        return violations;
    }

    private boolean overlaps(Room r1, Room r2) {
        final double tolerance = 2;

        return r1.getLeft() < r2.getRight() - tolerance &&
                r1.getRight() > r2.getLeft() + tolerance &&
                r1.getTop() < r2.getBottom() - tolerance &&
                r1.getBottom() > r2.getTop() + tolerance;
    }
}
