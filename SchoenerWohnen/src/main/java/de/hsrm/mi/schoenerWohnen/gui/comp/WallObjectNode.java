package de.hsrm.mi.schoenerWohnen.gui.comp;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.WallObject;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

public class WallObjectNode extends Pane {

    private final WallObject model;
    private final MainController mainController;

    public WallObjectNode(WallObject model, MainController controller) {
        this.model = model;
        this.mainController = controller;

        setPickOnBounds(false);
        drawSymbol();
        refreshFromModel();
        enableDragAlongWall();
    }

    private void drawSymbol() {
        Node symbol = switch (model.getT()) {
            case DOOR -> {
                yield drawDoor();
            }
            case WINDOW -> {
                Rectangle window = new Rectangle(model.getBreite(), 6, Color.LIGHTBLUE);
                window.setStroke(Color.BLACK);
                yield window;
            }
            case SOCKET -> {
                Circle socket = new Circle(6, Color.BLACK);
                Tooltip.install(socket, new Tooltip("🔌 Coming soon"));
                yield socket;
            }
        };
        getChildren().add(symbol);
    }

    private Line drawDoor() {
        Line doorLine = new Line(0, 0, 35, 35);
        doorLine.getStrokeDashArray().addAll(5d, 5d);
        doorLine.setStroke(Color.BLACK);
        doorLine.setStrokeWidth(3.0);

        Wall wall = model.getWall();
        if (wall == null) return null;

        double dx = wall.getEndX() - wall.getStartX();
        double dy = wall.getEndY() - wall.getStartY();
        double length = Math.hypot(dx, dy);

        double normX = dx / length;
        double normY = dy / length;

        double px = wall.getStartX() + model.getOffset() * normX;
        double py = wall.getStartY() + model.getOffset() * normY;

        setLayoutX(px);
        setLayoutY(py);

        double angleDeg;
        if (Math.abs(dx) > Math.abs(dy)) {
            if (dx > 0) {
                angleDeg = 90;
            } else {
                angleDeg = -90;
            }
        } else {
            if (dy > 0) {
                angleDeg = 180;
            } else {
                angleDeg = 0;
            }
        }

        doorLine.setRotate(angleDeg);

        return doorLine;
    }


    public void refreshFromModel() {
        Wall wall = model.getWall();
        if (wall == null) {
            wall = mainController.getProjectService().getCurrentProject().getWalls().stream()
                    .filter(w -> w.getId().equals(model.getWallId()))
                    .findFirst().orElse(null);
        }
        if (wall == null) return;


        double offset = model.getOffset();
        double dx = wall.getEndX() - wall.getStartX();
        double dy = wall.getEndY() - wall.getStartY();
        double length = Math.hypot(dx, dy);

        double normX = dx / length;
        double normY = dy / length;

        double px = wall.getStartX() + offset * normX;
        double py = wall.getStartY() + offset * normY;

        setLayoutX(px);
        setLayoutY(py);
    }

    private void enableDragAlongWall() {
    setOnMouseDragged(e -> {
        Wall wall = model.getWall();
        if (wall == null) return;

        double mouseX = e.getSceneX();
        double mouseY = e.getSceneY();

        Point2D scenePoint = new Point2D(mouseX, mouseY);
        Point2D localPoint = getParent().sceneToLocal(scenePoint);

        double offset = computeOffsetAlongWall(wall, localPoint.getX(), localPoint.getY());

        double wallLength = Math.hypot(
            wall.getEndX() - wall.getStartX(),
            wall.getEndY() - wall.getStartY()
        );
        offset = Math.max(0, Math.min(offset, wallLength));

        model.setOffset(offset);
        refreshFromModel();
        e.consume();
    });
}



    private double computeOffsetAlongWall(Wall wall, double x, double y) {
        double dx = wall.getEndX() - wall.getStartX();
        double dy = wall.getEndY() - wall.getStartY();
        double length = Math.hypot(dx, dy);
        double relX = x - wall.getStartX();
        double relY = y - wall.getStartY();
        return (relX * dx + relY * dy) / length;
    }
}
