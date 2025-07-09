package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.Collections;
import java.util.List;

/**
 * Exception, die alle gefundenen RuleViolation zusammenfasst.
 */
public class ValidationException extends RuntimeException {
    private final List<RuleViolation> violations;

    /**
     * @param violations Liste der aufgetretenen Regelverletzungen (nicht null, kann leer sein)
     */
    public ValidationException(List<RuleViolation> violations) {
        super(buildMessage(violations));
        this.violations = Collections.unmodifiableList(violations);
    }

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
     * Liefert die Liste der Regelverletzungen, die zum Fehlwurf führten.
     */
    public List<RuleViolation> getViolations() {
        return violations;
    }
}
