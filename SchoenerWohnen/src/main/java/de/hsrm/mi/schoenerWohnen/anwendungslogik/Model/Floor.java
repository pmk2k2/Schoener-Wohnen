package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.ArrayList;
import java.util.List;

public class Floor {
    private final List<Room> rooms = new ArrayList<>();
    private final List<Wall> walls = new ArrayList<>();
    private final List<FurnitureObject> furnitureObjects = new ArrayList<>();

    private int level;
    private String name;
    private double x = 0, y = 0, width = 300, height = 200;

    public Floor(String name) {
        this.name = name;
        this.level = 0;
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public void removeRoom(Room room) {
        rooms.remove(room);
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void addWall(Wall wall) {
        walls.add(wall);
    }

    public void removeWall(Wall wall) {
        walls.remove(wall);
    }

    public List<Wall> getWalls() {
        return walls;
    }

    public void addFurniture(FurnitureObject furniture) {
        furnitureObjects.add(furniture);
    }

    public void removeFurniture(FurnitureObject furniture) {
        furnitureObjects.remove(furniture);
    }

    public List<FurnitureObject> getFurnitureObjects() {
        return furnitureObjects;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    // Size
    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getLeft() {
        return x;
    }

    public double getRight() {
        return x + width;
    }

    public double getTop() {
        return y;
    }

    public double getBottom() {
        return y + height;
    }

    public void setSize(double width, double height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public String toString() {
        return name + " (Etage " + level + ")";
    }
}
