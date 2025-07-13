package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;

public class NoFurnitureOverlapRule implements Rule {

    private static final double EPS = 1.0;          

    @Override
    public List<RuleViolation> validate(Project project) {

        List<RuleViolation> violations = new ArrayList<>();

        List<Wall>      walls     = project.getWalls();
        List<Room>      rooms     = project.getRooms();
        List<FurnitureObject> furn = project.getFurnitureObjects();

        /* ---------- 1) jede Möbel-Instanz einzeln prüfen ---------- */
        for (FurnitureObject f : furn) {

            /* 1a – Kollision mit Wand */
            for (Wall w : walls) {
                if (intersectsWall(w, f)) {
                    violations.add(new RuleViolation(
                        "Möbelobjekt überschneidet sich mit einer Wand",
                        w, f));
                }
            }

            /* 1b – vollständig in irgendeinem Raum? */
            if (!isInsideAnyRoom(f, rooms)) {
                violations.add(new RuleViolation(
                    "Möbelobjekt befindet sich außerhalb eines Raums", f));
            }
        }

        /* ---------- 2) paarweises Überlappen zweier Möbel ---------- */
        for (int i = 0; i < furn.size(); i++) {
            FurnitureObject a = furn.get(i);

            // nur Paare i < j untersuchen, damit jede Kombi einmal drankommt
            for (int j = i + 1; j < furn.size(); j++) {
                FurnitureObject b = furn.get(j);

                if (!rectsOverlap(a, b)) continue;          // kein Kontakt

                /* beide stapelbar? -> erlaubt;  mindestens eins nicht? -> Fehler */
                if (!(a.isStackable() && b.isStackable())) {
                    violations.add(new RuleViolation(
                        "Diese beiden Objekte dürfen sich nicht überlappen",
                        a, b));
                }
            }
        }

        return violations;
    }

    /* ---------- Hilfsmethoden ---------- */

    /** Liegt f vollständig innerhalb mindestens eines Rooms? */
    private boolean isInsideAnyRoom(FurnitureObject f, List<Room> rooms) {
        double fx1 = f.getPosition().getX();
        double fy1 = f.getPosition().getY();
        double fx2 = fx1 + f.getBreite();
        double fy2 = fy1 + f.getLaenge();

        for (Room r : rooms) {
            if (fx1 >= r.getLeft() &&
                fy1 >= r.getTop() &&
                fx2 <= r.getRight() &&
                fy2 <= r.getBottom())
                return true;
        }
        return false;
    }

    /** Rechtecke zweier Möbel berühren/überlappen sich? (AABB-Test) */
    private boolean rectsOverlap(FurnitureObject a, FurnitureObject b) {
        if(!a.equals(b)) {
            double ax1 = a.getPosition().getX();
            double ay1 = a.getPosition().getY();
            double ax2 = ax1 + a.getBreite();
            double ay2 = ay1 + a.getLaenge();

            double bx1 = b.getPosition().getX();
            double by1 = b.getPosition().getY();
            double bx2 = bx1 + b.getBreite();
            double by2 = by1 + b.getLaenge();

            // kein Überlapp, falls eine Seite komplett “daneben” liegt
            return  ax1 < bx2 - EPS && ax2 > bx1 + EPS && ay1 < by2 - EPS && ay2 > by1 + EPS; 
        } else {
            return false;
        }
        
    }

    /** Schnitt Wand-Segment ↔ Möbel-Rechteck  */
    private boolean intersectsWall(Wall wall, FurnitureObject f) {
        double wx1 = wall.getStartX();
        double wy1 = wall.getStartY();
        double wx2 = wall.getEndX();
        double wy2 = wall.getEndY();

        double fx1 = f.getPosition().getX();
        double fy1 = f.getPosition().getY();
        double fx2 = fx1 + f.getBreite();
        double fy2 = fy1 + f.getLaenge();

        return lineIntersectsRect(wx1, wy1, wx2, wy2, fx1, fy1, fx2, fy2);
    }

    /* ↓↓↓ unverändert aus deiner Version ↓↓↓ */

    private boolean lineIntersectsRect(
            double x1, double y1, double x2, double y2,
            double rx1, double ry1, double rx2, double ry2) {

        return linesIntersect(x1, y1, x2, y2, rx1, ry1, rx2, ry1) ||
               linesIntersect(x1, y1, x2, y2, rx2, ry1, rx2, ry2) ||
               linesIntersect(x1, y1, x2, y2, rx2, ry2, rx1, ry2) ||
               linesIntersect(x1, y1, x2, y2, rx1, ry2, rx1, ry1);
    }

    private boolean linesIntersect(double x1, double y1, double x2, double y2,
                                   double x3, double y3, double x4, double y4) {

        double denom = (y4 - y3) * (x2 - x1) - (x4 - x3) * (y2 - y1);
        if (Math.abs(denom) < 2) return false;            // fast parallel

        double ua = ((x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3)) / denom;
        double ub = ((x2 - x1) * (y1 - y3) - (y2 - y1) * (x1 - x3)) / denom;

        return ua >= 0.0 && ua <= 1.0 && ub >= 0.0 && ub <= 1.0;
    }

    
}
