package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Room {
    private List<PlanObject> objects;
    private String name;
    private float breite;
    private float laenge;
    private RoomType roomType;

    public Room(String name, float breite, float länge, RoomType roomType) {
        this.name = name;
        this.breite = breite;
        this.laenge = laenge;
        this.roomType = roomType;
        this.objects = new ArrayList<>();
    }

    public void addObject(PlanObject object) {
        objects.add(object);
    }

    public void removeObject(UUID objectId) {
        objects.removeIf(obj -> obj.getId().equals(objectId));
    }

    public void setRoomType(RoomType type) {
        this.roomType = type;
    }

    public float area() {
        return breite * laenge;
    }

    public List<PlanObject> getObjects() {
        return objects;
    }

    public RoomType getRoomType() {
        return roomType;
    }

}