package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.List;
import java.util.Objects;


public class Coordinate {
    private int x;
    private int y;

    public Coordinate(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    public void translate(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    public List<Integer> toList() { return List.of(x, y); }

    public float distanceTo(Coordinate other) {
        Objects.requireNonNull(other, "other coordinate");
        int dx = this.x - other.x;
        int dy = this.y - other.y;
        return (int) Math.hypot(dx, dy);
    }

    @Override public int hashCode() { return Objects.hash(x, y); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinate c)) return false;
        return Integer.compare(c.x, x) == 0 &&
               Integer.compare(c.y, y) == 0;
    }

    @Override
    public String toString() {
        return "Coordinate[x=" + x + ", y=" + y + "]";
    }
}
