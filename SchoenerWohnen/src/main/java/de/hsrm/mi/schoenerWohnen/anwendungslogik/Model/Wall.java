package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Wall {
    private final UUID id = UUID.randomUUID();
    private UUID roomId;
    private double startX, startY, endX, endY;
    private final List<WallObject> wallObjects = new ArrayList<>();


    public Wall(double x1, double y1, double x2, double y2) {
        this.startX = x1;
        this.startY = y1;
        this.endX = x2;
        this.endY = y2;
    }
    

    public double getStartX() { return startX; }
    public double getStartY() { return startY; }
    public double getEndX()   { return endX;   }
    public double getEndY()   { return endY;   }

    public UUID getId() { return id; }

    public void update(double x1, double y1, double x2, double y2) {
        this.startX = x1;
        this.startY = y1;
        this.endX = x2;
        this.endY = y2;
    }



    @Override
    public Wall clone() {
        return new Wall(startX, startY, endX, endY);
    }

    public boolean isVertical() {
    return Math.abs(getEndX() - getStartX()) < 1e-3;
}

    public boolean isHorizontal() {
        return Math.abs(getEndY() - getStartY()) < 1e-3;
    }

    public double getLength() {
        if (isHorizontal()) return endX - startX;
        else if (isVertical()) return endY - startY;
        else return 0;

    }

    public void addWallObject(WallObject obj) {
        wallObjects.add(obj);
    }

    public List<WallObject> getWallObjects() {
        return wallObjects;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public void setRoomId(UUID id) {
        this.roomId = id;
    }

}
