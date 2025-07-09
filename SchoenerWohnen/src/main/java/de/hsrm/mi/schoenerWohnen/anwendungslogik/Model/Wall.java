package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.UUID;

public class Wall {
    private final UUID id = UUID.randomUUID();
    private double startX, startY, endX, endY;

    public Wall(double x1, double y1, double x2, double y2) {
        update(x1, y1, x2, y2);
    }

    public double getStartX() { return startX; }
    public double getStartY() { return startY; }
    public double getEndX()   { return endX;   }
    public double getEndY()   { return endY;   }

    public UUID getId() { return id; }

    /**
     * Führt eine gültige Wand-Ausrichtung durch (horizontal, vertikal oder schräg).
     * Automatisches Umdrehen bei Rückwärtsrichtung.
     */
    public void update(double sx, double sy, double ex, double ey) {
        if (isHorizontal(sy, ey)) {
            if (sx <= ex) {
                startX = sx; startY = sy;
                endX = ex;   endY = ey;
            } else {
                startX = ex; startY = ey;
                endX = sx;   endY = sy;
            }
        } else if (isVertical(sx, ex)) {
            if (sy <= ey) {
                startX = sx; startY = sy;
                endX = ex;   endY = ey;
            } else {
                startX = ex; startY = ey;
                endX = sx;   endY = sy;
            }
        } else {
            // Schräge Wand bleibt wie sie ist
            startX = sx; startY = sy;
            endX = ex;   endY = ey;
        }
    }

    private boolean isHorizontal(double y1, double y2) {
        return Math.abs(y1 - y2) < 1e-6;
    }

    private boolean isVertical(double x1, double x2) {
        return Math.abs(x1 - x2) < 1e-6;
    }

    public double length() {
        if (isHorizontal(startY, endY)) {
            return Math.abs(endX - startX);
        } else if (isVertical(startX, endX)) {
            return Math.abs(endY - startY);
        } else {
            // Diagonale Länge (Pythagoras)
            double dx = endX - startX;
            double dy = endY - startY;
            return Math.sqrt(dx * dx + dy * dy);
        }
    }

    public boolean isSamePosition(Wall o, double tol) {
        boolean bothHorizontal = isHorizontal(startY, endY) &&
                                isHorizontal(o.startY, o.endY);
        boolean bothVertical   = isVertical(startX, endX)   &&
                                isVertical(o.startX, o.endX);

        if (!(bothHorizontal || bothVertical)) return false;

        if (bothHorizontal) {
            // gleiche y-Koordinate?
            if (Math.abs(startY - o.startY) > tol) return false;

            double a1 = Math.min(startX, endX), a2 = Math.max(startX, endX);
            double b1 = Math.min(o.startX, o.endX), b2 = Math.max(o.startX, o.endX);

            double overlap = Math.min(a2, b2) - Math.max(a1, b1);
            return overlap >= tol;                 // 👉 echte Länge!
        } else {                                   // beide vertikal
            if (Math.abs(startX - o.startX) > tol) return false;

            double a1 = Math.min(startY, endY), a2 = Math.max(startY, endY);
            double b1 = Math.min(o.startY, o.endY), b2 = Math.max(o.startY, o.endY);

            double overlap = Math.min(a2, b2) - Math.max(a1, b1);
            return overlap >= tol;
        }
    }



    @Override
    public Wall clone() {
        return new Wall(startX, startY, endX, endY);
    }
}
