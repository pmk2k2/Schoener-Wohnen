package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;


/**
 * Die RuleEngine verwaltet und führt projektbezogene Validierungsregeln aus.
 * <p>
 * Sie ermöglicht die Registrierung eigener Regeln und liefert bei der Validierung
 * eine Liste aller festgestellten {@link RuleViolation}s zurück.
 */
public class RuleEngine {
    private final List<Rule> rules;


    /**
     * Erstellt eine neue {@code RuleEngine} mit vordefinierten Standardregeln.
     */
    public RuleEngine() {
        this.rules = new ArrayList<>();
        registerDefaultRules();
    }


    /**
     * Registriert alle standardmäßig aktivierten Regeln.
     */
    private void registerDefaultRules() {
        registerRule(new NoRoomOverlapRule());
        registerRule(new NoWallOverlapRule());
        registerRule(new NoFurnitureOverlapRule());

    }


    /**
     * Fügt eine benutzerdefinierte Regel zur Engine hinzu.
     *
     * @param rule Die hinzuzufügende Regel
     * @throws NullPointerException wenn {@code rule} null ist
     */
    public void registerRule(Rule rule) {
        Objects.requireNonNull(rule, "Rule cannot be null");
        rules.add(rule);
    }


    /**
     * Entfernt eine zuvor registrierte Regel.
     *
     * @param rule Die zu entfernende Regel
     * @return {@code true}, wenn erfolgreich entfernt; sonst {@code false}
     */
    public boolean unregisterRule(Rule rule) {
        return rules.remove(rule);
    }


    /**
     * Führt alle registrierten Regeln gegen das angegebene Projekt aus.
     *
     * @param project Das zu validierende Projekt
     * @return Unveränderbare Liste von Regelverletzungen
     * @throws NullPointerException wenn {@code project} null ist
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
                System.err.println("Validation rule '" + rule.getClass().getSimpleName() + "' failed: " + e.getMessage());
            }
        }
        return Collections.unmodifiableList(violations);
    }


    /**
     * Gibt eine unveränderbare Liste aller registrierten Regeln zurück.
     *
     * @return Liste der Regeln
     */
    public List<Rule> getRegisteredRules() {
        return Collections.unmodifiableList(rules);
    }
}
