package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Repräsentiert eine Regelverletzung, die bei der Validierung eines Projekts festgestellt wurde.
 * <p>
 * Jede RuleViolation enthält eine menschenlesbare Beschreibung sowie eine Liste
 * beteiligter Objekte (z. B. Raum, Möbel, Wand), auf die sich die Verletzung bezieht.
 */
public class RuleViolation {

    private final String message;
    private final List<Object> involvedObjects;


    /**
     * Erstellt eine neue Regelverletzung mit Beschreibung und beteiligten Objekten.
     *
     * @param message Beschreibung der Regelverletzung
     * @param objects Beteiligte Objekte, z. B. {@code Room}, {@code Wall}, {@code FurnitureObject} etc.
     */
    public RuleViolation(String message, Object... objects) {
        this.message = message;
        this.involvedObjects = List.of(objects);
    }


    /**
     * Gibt die Fehlermeldung zurück, die die Regelverletzung beschreibt.
     *
     * @return Die Fehlermeldung
     */
    public String getMessage() {
        return message;
    }


    /**
     * Gibt eine unveränderbare Liste der beteiligten Objekte zurück.
     *
     * @return Liste der Objekte, die an der Regelverletzung beteiligt sind
     */
    public List<Object> getInvolvedObjects() {
        return Collections.unmodifiableList(involvedObjects);
    }


    /**
     * Gibt alle beteiligten Objekte zurück, die dem angegebenen Typ entsprechen.
     *
     * @param clazz Die Klasse des gewünschten Typs
     * @param <T>   Der gewünschte Objekttyp
     * @return Liste der passenden Objekte
     */
    public <T> List<T> getObjectsOfType(Class<T> clazz) {
        return involvedObjects.stream()
                .filter(clazz::isInstance)
                .map(clazz::cast)
                .collect(Collectors.toList());
    }


    /**
     * Prüft, ob ein bestimmtes Objekt an dieser Regelverletzung beteiligt ist.
     *
     * @param obj Das zu prüfende Objekt
     * @return {@code true}, wenn beteiligt; sonst {@code false}
     */
    public boolean involves(Object obj) {
        return involvedObjects.contains(obj);
    }


    /**
     * Gibt eine lesbare Darstellung der Regelverletzung inklusive beteiligter Objekte zurück.
     *
     * @return String-Repräsentation der Verletzung
     */
    @Override
    public String toString() {
        return message + " → Beteiligte Objekte: " + Arrays.toString(involvedObjects.toArray());
    }
}
