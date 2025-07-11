package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;

public class NoFurnitureOverlapRule implements Rule {

    private static final double TOLERANCE = 2.0;

    @Override
    public List<RuleViolation> validate(Project project) {
        List<RuleViolation> violations = new ArrayList<>();
        List<Wall> walls = project.getWalls();
        List<FurnitureObject> furniture = project.getFurnitureObjects();
        List<Room> rooms = project.getRooms();

        for (FurnitureObject f : furniture) {
            // Wand-Kollision prüfen
            for (Wall wall : walls) {
                if (intersects(wall, f)) {
                    String msg = "Möbelobjekt überschneidet sich mit einer Wand";
                    violations.add(new RuleViolation(msg, wall, f));
                }
            }

            // Raumgrenze prüfen
            if (!isInsideAnyRoom(f, rooms)) {
                String msg = "Möbelobjekt befindet sich außerhalb eines Raums";
                violations.add(new RuleViolation(msg, f));
            }
        }

        return violations;
    }

    private boolean isInsideAnyRoom(FurnitureObject furniture, List<Room> rooms) {
        double fx1 = furniture.getPosition().getX();
        double fy1 = furniture.getPosition().getY();
        double fx2 = fx1 + furniture.getBreite();
        double fy2 = fy1 + furniture.getLaenge();

        for (Room room : rooms) {
            double rx1 = room.getLeft();
            double ry1 = room.getTop();
            double rx2 = room.getRight();
            double ry2 = room.getBottom();

            if (fx1 >= rx1 + TOLERANCE &&
                fy1 >= ry1 + TOLERANCE &&
                fx2 <= rx2 - TOLERANCE &&
                fy2 <= ry2 - TOLERANCE) {
                return true;
            }
        }
        return false;
    }

    private boolean intersects(Wall wall, FurnitureObject furniture) {
        double wx1 = wall.getStartX();
        double wy1 = wall.getStartY();
        double wx2 = wall.getEndX();
        double wy2 = wall.getEndY();

        double fx = furniture.getPosition().getX();
        double fy = furniture.getPosition().getY();
        double fw = furniture.getBreite();
        double fh = furniture.getLaenge();

        double fx1 = fx;
        double fy1 = fy;
        double fx2 = fx + fw;
        double fy2 = fy + fh;

        return lineIntersectsRect(wx1, wy1, wx2, wy2, fx1, fy1, fx2, fy2);
    }

    private boolean lineIntersectsRect(
        double x1, double y1, double x2, double y2,
        double rx1, double ry1, double rx2, double ry2
    ) {
        return linesIntersect(x1, y1, x2, y2, rx1, ry1, rx2, ry1) ||
               linesIntersect(x1, y1, x2, y2, rx2, ry1, rx2, ry2) ||
               linesIntersect(x1, y1, x2, y2, rx2, ry2, rx1, ry2) ||
               linesIntersect(x1, y1, x2, y2, rx1, ry2, rx1, ry1);
    }

    private boolean linesIntersect(double x1, double y1, double x2, double y2,
                                   double x3, double y3, double x4, double y4) {
        double denom = (y4 - y3) * (x2 - x1) - (x4 - x3) * (y2 - y1);
        if (Math.abs(denom) < TOLERANCE) return false;

        double ua = ((x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3)) / denom;
        double ub = ((x2 - x1) * (y1 - y3) - (y2 - y1) * (x1 - x3)) / denom;

        return ua >= 0.0 && ua <= 1.0 && ub >= 0.0 && ub <= 1.0;
    }
}
