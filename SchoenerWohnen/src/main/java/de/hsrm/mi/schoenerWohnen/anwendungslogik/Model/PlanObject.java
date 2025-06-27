package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;
import java.util.UUID;

public abstract class PlanObject implements Cloneable{
    UUID id;  
    Coordinate position;
    String name;
    float breite;
    float laenge;
    float rotation;


    public PlanObject(String name, float breite, float laenge) {
        id = UUID.randomUUID(); 
        this.name = name;
        this.breite = breite;
        this.laenge = laenge;
    }

    void move(float dx, float dy) {
        position = new Coordinate(dx, dy);
    }

    protected PlanObject clone() {
        try {
            return (PlanObject) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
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

    public void setBreite(float breite) {
        this.breite = breite;
    }

    public float getLaenge() {
        return laenge;
    }

    public void setLaenge(float länge) {
        this.laenge = länge;
    }

    public float getRotation() {
        return rotation;
    }

    public void setRotation(float rotation) {
        this.rotation = rotation;
    }


}
