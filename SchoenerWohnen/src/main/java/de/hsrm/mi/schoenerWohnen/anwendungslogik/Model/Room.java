package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Room {

    private final UUID id = UUID.randomUUID();
    private final Coordinate origin;
    private double width, height;
    private final List<Wall> walls = new ArrayList<>(4);
    private final List<PlanObject> planObjects = new ArrayList<>();
    private List<WallObject> wallObjects = new ArrayList<>();


    double oldLeft, oldTop, oldRight, oldBottom;

    public Room(Coordinate origin, double width, double height) {
        this.origin = origin;
        this.width = width;
        this.height = height;
        rebuildWalls();
    }

    private void rebuildWalls() {
        walls.clear();

        double x1 = origin.getX();
        double y1 = origin.getY();
        double x2 = x1 + width;
        double y2 = y1 + height;

        walls.clear();
        walls.add(new Wall(x1, y1, x2, y1));   // север
        walls.add(new Wall(x2, y1, x2, y2));   // восток  (y1 → y2)
        walls.add(new Wall(x2, y2, x1, y2));   // юг
        walls.add(new Wall(x1, y2, x1, y1));   // запад   (y2 → y1)

        walls.forEach(w ->
        System.out.printf("Wall  %6.1f,%6.1f  →  %6.1f,%6.1f%n",
            w.getStartX(), w.getStartY(), w.getEndX(), w.getEndY()));
    }


    public UUID getId() {
        return id;
    }

    public List<Wall> getWalls() {
        return walls;
    }

    public void move(double dx, double dy) {
        origin.translate((int) dx, (int) dy);

        for (Wall w : walls) {
            w.update(
                w.getStartX() + dx, w.getStartY() + dy,
                w.getEndX() + dx, w.getEndY() + dy
            );
        }
    }

    public void resize(Double newLeft, Double newTop, Double newRight, Double newBottom) {
        
        double left = pick(newLeft, origin.getX());
        double top = pick(newTop, origin.getY());
        double right = pick(newRight, origin.getX() + width);
        double bottom = pick(newBottom, origin.getY() + height);

        if (right - left < 1) right = left + 1;
        if (bottom - top < 1) bottom = top + 1;

        origin.setX((int) left);
        origin.setY((int) top);
        width = right - left;
        height = bottom - top;

        walls.get(0).update(left, top, right, top);         
        walls.get(1).update(right, top, right, bottom);     
        walls.get(2).update(right, bottom, left, bottom);   
        walls.get(3).update(left, bottom, left, top);      
    }

    private static double pick(Double candidate, double fallback) {
        return (candidate == null || candidate.isNaN()) ? fallback : candidate;
    }

    public double getLeft() {
        return origin.getX();
    }

    public double getTop() {
        return origin.getY();
    }

    public double getRight() {
        return origin.getX() + width;
    }

    public double getBottom() {
        return origin.getY() + height;
    }




    public double getOldLeft() {
        return oldLeft;
    }

    public double getOldTop() {
        return oldTop;
    }

    public double getOldRight() {
        return oldRight;
    }

    public double getOldBottom() {
        return oldBottom;
    }




    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getArea() {
        return width * height;
    }



    /* ---------- PlanObjects ---------- */

    public List<PlanObject> getPlanObjects() { return planObjects; }

    public void addPlanObject(PlanObject p) {
        Objects.requireNonNull(p);
        if (planObjects.contains(p)) return;
        planObjects.add(p);
        p.setRoomId(id);
    }

    public void removePlanObject(PlanObject p) {
        Objects.requireNonNull(p);
        if (planObjects.remove(p)) {
            if (id.equals(p.getRoomId())) {
                p.setRoomId(null);
            }
        }
    }

    public List<FurnitureObject> getFurnitureObjects() {
        return planObjects.stream()
                        .filter(FurnitureObject.class::isInstance)
                        .map(FurnitureObject.class::cast)
                        .toList();
    }



    /* ------------------------------------------------------------
    *  WANDOBJEKTE  –  Convenience-API auf Room-Ebene
    * -----------------------------------------------------------*/

    /** Liefert alle WallObjects, die in diesem Raum liegen. */
    public void addWallObject(WallObject wo) {
        Objects.requireNonNull(wo);
        planObjects.add(wo);
        wo.setRoomId(this.id);
    }

    /** Gibt alle WallObject-Instanzen im Raum zurück */
    public List<WallObject> getWallObjects() {
        return planObjects.stream()
                        .filter(o -> o instanceof WallObject)
                        .map(o -> (WallObject)o)
                        .toList();
    }

    /** Entfernt ein Wandobjekt wieder aus dem Raum. */
    public void removeWallObject(WallObject obj) {
        Objects.requireNonNull(obj);

        if (planObjects.remove(obj)) {     
            if (id.equals(obj.getRoomId())) {
                obj.setRoomId(null);
            }
        }
    }


}
