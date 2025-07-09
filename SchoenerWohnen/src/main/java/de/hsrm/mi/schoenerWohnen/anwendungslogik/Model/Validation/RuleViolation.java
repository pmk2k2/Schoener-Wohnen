package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Beschreibt eine Regelverletzung mit beliebigen beteiligten Objekten.
 */
public class RuleViolation {

    private final String message;
    private final List<Object> involvedObjects;

    public RuleViolation(String message, Object... objects) {
        this.message = message;
        this.involvedObjects = List.of(objects);
    }

    public String getMessage() {
        return message;
    }

    public List<Object> getInvolvedObjects() {
        return Collections.unmodifiableList(involvedObjects);
    }

    /**
     * Gibt nur die Objekte eines bestimmten Typs zurück (z. B. nur Rooms).
     */
    public <T> List<T> getObjectsOfType(Class<T> clazz) {
        return involvedObjects.stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return message + " → Beteiligte Objekte: " + Arrays.toString(involvedObjects.toArray());
    }
}
