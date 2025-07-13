package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.UUID;

public class FurnitureObject extends PlanObject {
    private boolean stackable;
    private UUID roomId;

    public void setStackable(boolean stackable) {
        this.stackable = stackable;
    }

    public UUID getRoomId() {
        return roomId;
    }

    public void setRoomId(UUID roomId) {
        this.roomId = roomId;
    }

    public FurnitureObject(String name, int breite, int laenge, boolean stackable, Coordinate position) {
        super(name, breite, laenge, position);
        this.stackable = stackable;
    }

    void rotate(float angle) {
        super.rotation += angle;
    }

    public boolean isStackable() {
        return stackable;
    }


}
