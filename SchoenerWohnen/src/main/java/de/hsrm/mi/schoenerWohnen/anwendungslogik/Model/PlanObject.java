package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;
import java.util.UUID;

public abstract class PlanObject {
    UUID id;  
    Coordinate position;

    public PlanObject() {
        id = UUID.randomUUID(); 
    }
}
