package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.Collections;
import java.util.List;


/**
 * Eine Laufzeit-Exception, die bei Regelverletzungen im Validierungsprozess ausgelöst wird.
 * <p>
 * Die ValidationException enthält eine Liste von {@link RuleViolation}-Objekten,
 * die detaillierte Informationen über die aufgetretenen Fehler liefern.
 */
public class ValidationException extends RuntimeException {
    private final List<RuleViolation> violations;


    /**
     * Erstellt eine neue {@code ValidationException} mit einer Liste von Regelverletzungen.
     *
     * @param violations Die Liste der festgestellten Regelverletzungen
     */
    public ValidationException(List<RuleViolation> violations) {
        super(buildMessage(violations));
        this.violations = Collections.unmodifiableList(violations);
    }


    /**
     * Erstellt eine lesbare Fehlermeldung aus der Liste der Regelverletzungen.
     *
     * @param violations Die Liste der Regelverletzungen
     * @return Formatierte Fehlermeldung
     */
    private static String buildMessage(List<RuleViolation> violations) {
        if (violations.isEmpty()) {
            return "Validation failed with no violations.";
        }
        StringBuilder sb = new StringBuilder("Validation failed:");
        for (RuleViolation v : violations) {
            sb.append("\n - ").append(v.getMessage());
        }
        return sb.toString();
    }


    /**
     * Gibt die Liste der bei der Validierung festgestellten Regelverletzungen zurück.
     *
     * @return Eine unveränderbare Liste von {@link RuleViolation}
     */
    public List<RuleViolation> getViolations() {
        return violations;
    }
}
