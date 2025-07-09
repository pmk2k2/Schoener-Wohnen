package de.hsrm.mi.schoenerWohnen.gui.comp;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

public class WallNode extends Line {
    private  Wall wall;

    public WallNode(Wall wall) {
        this.wall = wall;
        setStroke(Color.BLACK);
        setStrokeWidth(4);
        syncWithModel();
    }

    /* ❷: neuer Setter */
    public void setWall(Wall newWall) {
        this.wall = newWall;
        syncWithModel();
    }


    public void syncWithModel() {
        setStartX(wall.getStartX());
        setStartY(wall.getStartY());
        setEndX(wall.getEndX());
        setEndY(wall.getEndY());
    }

    public Wall getWall() {
        return wall;
    }

    public void updateFromView() {
        wall.update(getStartX(), getStartY(), getEndX(), getEndY());
    }
}
