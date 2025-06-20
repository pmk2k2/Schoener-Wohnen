package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.util.List;
import java.util.Objects;

public class Coordinate {
    private float x;
    private float y;

    public Coordinate(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return getX();
    }

    public float getY() {
        return getY();
    }

    public List<Float> toList() {
        return List.of(x, y);
    }

    public void setX(float x) {
        this.x = x;
    }

    public void setY(float y) {
        this.y = y;
    }

    public float distanceTo(Coordinate other) {
        Objects.requireNonNull(other, "other coordinate");
        float dx = this.x - other.x;
        float dy = this.y - other.y;
        return (float) Math.hypot(dx, dy);

    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinate)) return false;
        Coordinate that = (Coordinate) o;
        return Float.compare(that.x, x) == 0 && Float.compare(that.y, y) == 0;
    }


    @Override
    public String toString() {
        return "Coordinate [x=" + x + ", y=" + y + "]";
    }



    
}
