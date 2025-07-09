package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;
import java.util.Objects;
import java.util.UUID;

public abstract class PlanObject implements Cloneable{
    UUID id;  
    Coordinate position;
    String name;
    int breite;
    int laenge;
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
            // Глубокое копирование позиции
            cloned.position = new Coordinate(
                this.position.getX(),
                this.position.getY()
            );
            return cloned;
        } catch (CloneNotSupportedException e) {
            // Это не может произойти, т.к. мы реализуем Cloneable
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

    public void setBreite(int breite) {
        this.breite = breite;
    }

    public float getLaenge() {
        return laenge;
    }

    public void setLaenge(int länge) {
        this.laenge = länge;
    }

    public float getRotation() {
        return rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlanObject)) return false;
        PlanObject that = (PlanObject) o;
        return position.equals(that.position);
    }

    @Override
    public int hashCode() {
        return Objects.hash(position);
    }

}
