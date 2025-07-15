package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.WallObject;

/**
 * Regel zur Vermeidung von ungültigen Positionierungen von Möbelobjekten.
 * Diese Regel stellt sicher, dass Möbel:
 *   + sich nicht mit Wänden überschneiden</li>
 *   + innerhalb eines gültigen Raums platziert sind</li>
 *   + sich nur überlappen dürfen, wenn sie stapelbar sind</li>
 */
public class NoFurnitureOverlapRule implements Rule {


    /** Toleranzwert für Kollisionserkennung bei Möbelüberschneidung. */
    private static final double EPS = 1.0;


    /**
     * Führt die Regelprüfung auf alle Möbel im Projekt aus.
     *
     * @param project Das zu prüfende Projekt
     * @return Liste aller erkannten Regelverletzungen
     */
    @Override
    public List<RuleViolation> validate(Project project) {

        List<RuleViolation> violations = new ArrayList<>();

        // Alle Räume (auch von Etagen)
        List<Room> rooms = new ArrayList<>(project.getRooms());
        project.getFloors().forEach(fl -> rooms.addAll(fl.getRooms()));


        // Alle Möbel im Projekt
        List<FurnitureObject> furn = rooms.stream()
                                          .flatMap(r -> r.getFurnitureObjects().stream())
                                          .toList();

        List<Wall> walls = project.getWalls();


        // 1. Möbel kollidieren mit Wand oder außerhalb eines Raums
        for (FurnitureObject f : furn) {

            for (Wall w : walls) {
                if (intersectsWall(w, f)) {
                    violations.add(new RuleViolation(
                        "Möbelobjekt überschneidet sich mit einer Wand",
                        w, f));
                }
            }

            if (!isInsideAnyRoom(f, rooms)) {
                violations.add(new RuleViolation(
                    "Möbelobjekt befindet sich außerhalb eines Raums", f));
            }
        }


        // 2. Möbel überlappen sich im selben Raum ohne Stackbarkeit
        for (int i = 0; i < furn.size(); i++) {
            FurnitureObject a = furn.get(i);

            for (int j = i + 1; j < furn.size(); j++) {
                FurnitureObject b = furn.get(j);

                if (!Objects.equals(a.getRoomId(), b.getRoomId())) continue;

                if (!rectsOverlap(a, b)) continue;

                if (!(a.isStackable() && b.isStackable())) {
                    violations.add(new RuleViolation(
                        "Diese beiden Objekte dürfen sich nicht überlappen",
                        a, b));
                }
            }
        }

        List<WallObject> wallObjects = project.getRooms().stream()
            .flatMap(room -> room.getWallObjects().stream())
            .collect(Collectors.toList());

        for (FurnitureObject f : furn) {
            for (WallObject wo : wallObjects) {
                if (intersectsWallObject(wo, f)) {
                    violations.add(new RuleViolation(
                        "Möbel überschneidet sich mit einem Wandobjekt (z. B. Tür oder Fenster)",
                        wo, f));
                }
            }
        }


        return violations;
    }


    /**
     * Prüft, ob sich ein Möbel vollständig innerhalb eines der angegebenen Räume befindet.
     */
    private boolean isInsideAnyRoom(FurnitureObject f, List<Room> rooms) {
        double fx1 = f.getPosition().getX();
        double fy1 = f.getPosition().getY();
        double fx2 = fx1 + f.getBreite();
        double fy2 = fy1 + f.getLaenge();

        for (Room r : rooms) {
            if (fx1 >= r.getLeft() &&
                fy1 >= r.getTop()  &&
                fx2 <= r.getRight() &&
                fy2 <= r.getBottom())
                return true;
        }
        return false;
    }


    /**
     * Prüft, ob sich die Rechtecke zweier Möbelobjekte überlappen.
     */
    private boolean rectsOverlap(FurnitureObject a, FurnitureObject b) {
        if (a.equals(b)) return false;

        double ax1 = a.getPosition().getX();
        double ay1 = a.getPosition().getY();
        double ax2 = ax1 + a.getBreite();
        double ay2 = ay1 + a.getLaenge();

        double bx1 = b.getPosition().getX();
        double by1 = b.getPosition().getY();
        double bx2 = bx1 + b.getBreite();
        double by2 = by1 + b.getLaenge();

        return  ax1 < bx2 - EPS && ax2 > bx1 + EPS &&
                ay1 < by2 - EPS && ay2 > by1 + EPS;
    }


    /**
     * Prüft, ob eine Wand mit einem Möbelrechteck kollidiert.
     */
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


    /**
     * Prüft, ob eine Linie (z. B. Wand) ein Rechteck (z. B. Möbel) schneidet.
     */
    private boolean lineIntersectsRect(
            double x1, double y1, double x2, double y2,
            double rx1, double ry1, double rx2, double ry2) {

        return linesIntersect(x1, y1, x2, y2, rx1, ry1, rx2, ry1) ||
               linesIntersect(x1, y1, x2, y2, rx2, ry1, rx2, ry2) ||
               linesIntersect(x1, y1, x2, y2, rx2, ry2, rx1, ry2) ||
               linesIntersect(x1, y1, x2, y2, rx1, ry2, rx1, ry1);
    }


    /**
     * Geometrische Kreuzung zweier Liniensegmente.
     */
    private boolean linesIntersect(double x1, double y1, double x2, double y2,
                                   double x3, double y3, double x4, double y4) {

        double denom = (y4 - y3) * (x2 - x1) - (x4 - x3) * (y2 - y1);
        if (Math.abs(denom) < 2) return false;

        double ua = ((x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3)) / denom;
        double ub = ((x2 - x1) * (y1 - y3) - (y2 - y1) * (x1 - x3)) / denom;

        return ua >= 0.0 && ua <= 1.0 && ub >= 0.0 && ub <= 1.0;
    }


    /**
     * Prüft, ob ein Wandobjekt mit einem Möbel kollidiert.
     */
    private boolean intersectsWallObject(WallObject wo, FurnitureObject f) {
        Wall wall = wo.getWall();
        if (wall == null) return false;

        // Wandsegment
        double wx1 = wall.getStartX();
        double wy1 = wall.getStartY();
        double wx2 = wall.getEndX();
        double wy2 = wall.getEndY();

        // Richtung der Wand (normiert)
        double dx = wx2 - wx1;
        double dy = wy2 - wy1;
        double length = Math.hypot(dx, dy);
        if (length == 0) return false;

        double nx = dx / length;
        double ny = dy / length;

        // Senkrecht zur Wand (für Höhe)
        double perpX = -ny;
        double perpY = nx;

        // Mittelpunkt des WallObject entlang der Wand
        double px = wx1 + wo.getOffset() * nx;
        double py = wy1 + wo.getOffset() * ny;

        // Rechteckkoordinaten des WallObject (z. B. Tür)
        double halfWidth = 60 / 2.0;
        double halfHeight = 60 / 2.0;

        // 4 Ecken des WallObjects berechnen
        double x1 = px - halfWidth * nx - halfHeight * perpX;
        double y1 = py - halfWidth * ny - halfHeight * perpY;
        double x2 = px + halfWidth * nx + halfHeight * perpX;
        double y2 = py + halfWidth * ny + halfHeight * perpY;

        // Bounding Box für WallObject (vereinfachte Annäherung)
        double wallMinX = Math.min(x1, x2);
        double wallMaxX = Math.max(x1, x2);
        double wallMinY = Math.min(y1, y2);
        double wallMaxY = Math.max(y1, y2);

        // Möbelrechteck
        double fx1 = f.getPosition().getX();
        double fy1 = f.getPosition().getY();
        double fx2 = fx1 + f.getBreite();
        double fy2 = fy1 + f.getLaenge();

        // Rechteckkollision prüfen
        return fx1 < wallMaxX && fx2 > wallMinX &&
            fy1 < wallMaxY && fy2 > wallMinY;
    }



    
}
