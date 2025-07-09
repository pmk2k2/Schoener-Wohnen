package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation;

import java.util.ArrayList;
import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;

public class NoWallOverlapRule implements Rule {

    private static final double TOLERANCE = 1.0;

    @Override
    public List<RuleViolation> validate(Project project) {
        List<RuleViolation> violations = new ArrayList<>();
        List<Wall> walls = project.getWalls();

        for (int i = 0; i < walls.size(); i++) {
            Wall w1 = walls.get(i);
            for (int j = i + 1; j < walls.size(); j++) {
                Wall w2 = walls.get(j);

                if (w1 != w2 && intersects(w1, w2)) {
                    String msg = "Wand überschneidet sich mit einer anderen Wand";
                    violations.add(new RuleViolation(msg, w1, w2));
                }
            }
        }

        return violations;
    }

    private boolean intersects(Wall w1, Wall w2) {
        double x1 = w1.getStartX(), y1 = w1.getStartY();
        double x2 = w1.getEndX(),   y2 = w1.getEndY();
        double x3 = w2.getStartX(), y3 = w2.getStartY();
        double x4 = w2.getEndX(),   y4 = w2.getEndY();

        return linesIntersect(x1, y1, x2, y2, x3, y3, x4, y4);
    }

    // JavaFX-like Line2D.intersects implementation with tolerance
    private boolean linesIntersect(double x1, double y1, double x2, double y2,
                                   double x3, double y3, double x4, double y4) {

        double denom = (y4 - y3) * (x2 - x1) - (x4 - x3) * (y2 - y1);

        if (Math.abs(denom) < TOLERANCE) return false; // parallel or coincident

        double ua = ((x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3)) / denom;
        double ub = ((x2 - x1) * (y1 - y3) - (y2 - y1) * (x1 - x3)) / denom;

        return ua > 0.0 && ua < 1.0 && ub > 0.0 && ub < 1.0;
    }
}
