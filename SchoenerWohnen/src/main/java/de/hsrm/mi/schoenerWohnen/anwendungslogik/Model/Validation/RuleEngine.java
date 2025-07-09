package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;

/**
 * Führt alle registrierten Regeln auf einem Projekt aus.
 */
public class RuleEngine {
    private final List<Rule> rules;

    /**
     * Initializes the engine and registers default validation rules.
     */
    public RuleEngine() {
        this.rules = new ArrayList<>();
        registerDefaultRules();
    }

    /**
     * Registers built-in project validation rules.
     * Extend this method to add more rule implementations.
     */
    private void registerDefaultRules() {
        registerRule(new NoRoomOverlapRule());
        registerRule(new NoWallOverlapRule());
        // TODO: register additional rules, e.g.:
        // registerRule(new RoomWithinFloorBoundsRule());
        // registerRule(new WallIntersectionRule());
        // registerRule(new FurniturePlacementRule());
    }

    /**
     * Programmatically registers a custom rule.
     * @param rule the Rule implementation to add; must not be null
     */
    public void registerRule(Rule rule) {
        Objects.requireNonNull(rule, "Rule cannot be null");
        rules.add(rule);
    }

    /**
     * Unregisters a previously registered rule.
     * @param rule the Rule to remove
     * @return true if the rule was found and removed
     */
    public boolean unregisterRule(Rule rule) {
        return rules.remove(rule);
    }

    /**
     * Validates the given project against all registered rules.
     * @param project the Project to validate; must not be null
     * @return list of violations (empty if no rule was violated)
     */
    public List<RuleViolation> validate(Project project) {
        Objects.requireNonNull(project, "Project cannot be null");
        List<RuleViolation> violations = new ArrayList<>();
        for (Rule rule : rules) {
            try {
                List<RuleViolation> result = rule.validate(project);
                if (result != null) {
                    violations.addAll(result);
                }
            } catch (Exception e) {
                // In production, replace with proper logging
                System.err.println("Validation rule '" + rule.getClass().getSimpleName() + "' failed: " + e.getMessage());
            }
        }
        return Collections.unmodifiableList(violations);
    }

    /**
     * @return unmodifiable list of currently registered rules
     */
    public List<Rule> getRegisteredRules() {
        return Collections.unmodifiableList(rules);
    }
}
