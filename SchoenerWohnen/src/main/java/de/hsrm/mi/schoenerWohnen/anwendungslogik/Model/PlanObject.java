package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;
import java.util.Objects;
import java.util.UUID;

public abstract class PlanObject implements Cloneable{
    UUID id;
    protected UUID roomId;
    Coordinate position;
    String name;
    float breite;
    float laenge;
    float rotation;


    public PlanObject(String name, int breite, int laenge, Coordinate position) {
        id = UUID.randomUUID(); 
        this.name = name;
        this.breite = breite;
        this.laenge = laenge;
        this.position = Objects.requireNonNull(position, "Position cannot be null");

    }

    void move(int dx, int dy) {
        this.position = new Coordinate(
            this.position.getX() + dx,
            this.position.getY() + dy
        );
    }

    @Override
    public PlanObject clone() {
        try {
            PlanObject cloned = (PlanObject) super.clone();
            cloned.position = new Coordinate(
                this.position.getX(),
                this.position.getY()
            );
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public Coordinate getPosition() {
        return position;
    }

    public void setPosition(Coordinate position) {
        this.position = position;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public float getBreite() {
        return breite;
    }

    public void setBreite(float newW) {
        this.breite = newW;
    }

    public float getLaenge() {
        return laenge;
    }

    public void setLaenge(float newL) {
        this.laenge = newL;
    }

    public float getRotation() {
        return rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    public UUID getRoomId()   { return roomId; }
    public void setRoomId(UUID id) { this.roomId = id; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlanObject p)) return false;
        return id.equals(p.id);
    }
    
    @Override public int hashCode() { return id.hashCode(); }


    public String getType() {
        return this instanceof FurnitureObject ? "furniture"
             : this instanceof WallObject ? "wall"
             : "unknown";
    }
}
