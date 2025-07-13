package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.UUID;

public class WallObject extends PlanObject {

    public enum Type { WINDOW, DOOR, SOCKET }

    private final Type type;
    private Wall wall;
    private double offset;
    private UUID wallId;
 // расстояние от начала стены

    public WallObject(String name, int width, Coordinate position, Type type) {
        super(name, width, 10, position); // 10 = "symbolic" height
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    public Wall getWall() {
        return wall;
    }

    public void setWall(Wall wall) {
        this.wall = wall;
    }

    public double getOffset() {
        return offset;
    }

    public void setOffset(double offset) {
        this.offset = offset;
        setPosition(calcPosition(wall, offset));
    }

    // вычисляет абсолютную позицию на основе offset
    private static Coordinate calcPosition(Wall wall, double offset) {
        double dx = wall.getEndX() - wall.getStartX();
        double dy = wall.getEndY() - wall.getStartY();
        double len = Math.hypot(dx, dy);

        double nx = wall.getStartX() + offset * (dx / len);
        double ny = wall.getStartY() + offset * (dy / len);

        return new Coordinate((int) nx, (int) ny);
    }

    public UUID getWallId() {
        return wallId;
    }

    public void setWallId(UUID wallId) {
        this.wallId = wallId;
    }
}
