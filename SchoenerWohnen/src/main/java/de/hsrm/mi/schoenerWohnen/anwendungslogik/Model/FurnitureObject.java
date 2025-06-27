package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;


public class FurnitureObject extends PlanObject {
    private boolean stackable;

    public FurnitureObject(String name, float breite, float laenge, boolean stackable) {
        super(name, breite, laenge);
        this.stackable = stackable;
    }

    void rotate(float angle) {
        super.rotation += angle;
    }

    public boolean isStackable() {
        return stackable;
    }


}
