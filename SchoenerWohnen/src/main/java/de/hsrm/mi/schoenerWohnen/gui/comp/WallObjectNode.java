package de.hsrm.mi.schoenerWohnen.gui.comp;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.WallObject;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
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
        Node symbol = switch (model.getType()) {
            case DOOR -> {
                Line doorLine = new Line(0, 0, 35, 35);
                doorLine.getStrokeDashArray().addAll(5d, 5d);
                doorLine.setStroke(Color.BLACK);
                doorLine.setStrokeWidth(3.0); // << Dicker gemacht
                yield doorLine;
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

    public void refreshFromModel() {
        Wall wall = mainController.getProjectService().getCurrentProject()
                                  .getWalls().stream()
                                  .filter(w -> w.getId().equals(model.getWallId()))
                                  .findFirst().orElse(null);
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
            Wall wall = mainController.getProjectService().getCurrentProject()
                                      .getWalls().stream()
                                      .filter(w -> w.getId().equals(model.getWallId()))
                                      .findFirst().orElse(null);
            if (wall == null) return;

            double mx = e.getX() + getLayoutX();
            double my = e.getY() + getLayoutY();
            double offset = computeOffsetAlongWall(wall, mx, my);

            model.setOffset(offset);
            refreshFromModel();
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
