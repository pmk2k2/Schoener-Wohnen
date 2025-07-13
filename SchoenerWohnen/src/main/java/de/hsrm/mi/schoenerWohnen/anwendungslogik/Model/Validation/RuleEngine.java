package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;


public class RuleEngine {
    private final List<Rule> rules;


    public RuleEngine() {
        this.rules = new ArrayList<>();
        registerDefaultRules();
    }


    private void registerDefaultRules() {
        registerRule(new NoRoomOverlapRule());
        registerRule(new NoWallOverlapRule());
        registerRule(new NoFurnitureOverlapRule());

    }


    public void registerRule(Rule rule) {
        Objects.requireNonNull(rule, "Rule cannot be null");
        rules.add(rule);
    }


    public boolean unregisterRule(Rule rule) {
        return rules.remove(rule);
    }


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
                System.err.println("Validation rule '" + rule.getClass().getSimpleName() + "' failed: " + e.getMessage());
            }
        }
        return Collections.unmodifiableList(violations);
    }


    public List<Rule> getRegisteredRules() {
        return Collections.unmodifiableList(rules);
    }
}
