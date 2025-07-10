package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.Collections;
import java.util.List;


public class ValidationException extends RuntimeException {
    private final List<RuleViolation> violations;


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


    public List<RuleViolation> getViolations() {
        return violations;
    }
}
