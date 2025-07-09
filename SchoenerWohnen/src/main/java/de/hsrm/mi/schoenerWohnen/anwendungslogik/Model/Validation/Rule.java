package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;

public interface Rule {
        List<RuleViolation> validate(Project project);

}
