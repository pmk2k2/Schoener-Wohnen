package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Room {

    private final UUID id = UUID.randomUUID();
    private final Coordinate origin;
    private double width, height;
    private final List<Wall> walls = new ArrayList<>(4);
    double oldLeft, oldTop, oldRight, oldBottom;

    public Room(Coordinate origin, double width, double height) {
        this.origin = origin;
        this.width = width;
        this.height = height;
        rebuildWalls();
    }

    private void rebuildWalls() {
        walls.clear();

        double x = origin.getX();
        double y = origin.getY();
        double right = x + width;
        double bottom = y + height;

        walls.add(new Wall(x, y, right, y));       // Oben
        walls.add(new Wall(right, y, right, bottom)); // Rechts
        walls.add(new Wall(right, bottom, x, bottom)); // Unten
        walls.add(new Wall(x, bottom, x, y));      // Links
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
}
