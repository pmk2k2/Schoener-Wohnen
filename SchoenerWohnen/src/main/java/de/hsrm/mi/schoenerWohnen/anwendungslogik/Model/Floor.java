package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.ArrayList;
import java.util.List;

public class Floor {
    private final List<Room> rooms;
    private int level;

    public Floor(int level) {
        this.level = level;
        this.rooms = new ArrayList<>();
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public void removeRoom(Room room) {
        rooms.remove(room);
    }

    public List<Room> getRoomsByType(RoomType type) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if (room.getRoomType() == type) {
                result.add(room);
            }
        }
        return result;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public int getLevel() {
        return level;
    }

}