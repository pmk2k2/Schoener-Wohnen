package de.hsrm.mi.schoenerWohnen.gui.comp;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.ChangeWallCommand;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

public class WallNode extends Pane {
    private Wall wall;
    private final Line line = new Line();
    private final Circle startHandle = new Circle(6, Color.BLUE);
    private final Circle endHandle   = new Circle(6, Color.BLUE);
    private final MainController mainController;
    private double oldStartX, oldStartY, oldEndX, oldEndY;

    private void backupWallCoordinates() {
        oldStartX = wall.getStartX();
        oldStartY = wall.getStartY();
        oldEndX = wall.getEndX();
        oldEndY = wall.getEndY();
    }
    private double dragStartX, dragStartY;

    public WallNode(Wall wall, MainController mainController) {
        this.wall = wall;
        this.mainController = mainController;


        setPickOnBounds(false);
        line.setPickOnBounds(false);
        startHandle.setPickOnBounds(true);
        endHandle  .setPickOnBounds(true);

        line.setStroke(Color.BLACK);
        line.setStrokeWidth(4);

        getChildren().addAll(line, startHandle, endHandle);

        syncWithModel();
        setupResizeHandles();
    }

    public void enableLineDrag() {
        line.setCursor(Cursor.MOVE);

        line.setOnMousePressed(e -> {
            if (e.isPrimaryButtonDown()) {
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
                backupWallCoordinates();  // store old for MoveCommand
                e.consume();
            }
        });

        line.setOnMouseDragged(e -> {
            double dx = e.getSceneX() - dragStartX;
            double dy = e.getSceneY() - dragStartY;
            line.setStartX(line.getStartX() + dx);
            line.setStartY(line.getStartY() + dy);
            line.setEndX(  line.getEndX()   + dx);
            line.setEndY(  line.getEndY()   + dy);
            syncHandlePositions();
            updateFromView();
            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            e.consume();
        });

        line.setOnMouseReleased(e -> {

            mainController.execute(
                new ChangeWallCommand(
                    mainController.getProjectService(),
                    wall, oldStartX, oldStartY, oldEndX, oldEndY
                )
            );
            e.consume();
        });
    }

    public void syncWithModel() {
        line.setStartX(wall.getStartX());
        line.setStartY(wall.getStartY());
        line.setEndX(  wall.getEndX());
        line.setEndY(  wall.getEndY());
        syncHandlePositions();
    }

    private void syncHandlePositions() {
        startHandle.setCenterX(line.getStartX());
        startHandle.setCenterY(line.getStartY());
        endHandle  .setCenterX(line.getEndX());
        endHandle  .setCenterY(line.getEndY());
    }

    public void updateFromView() {
        wall.update(line.getStartX(), line.getStartY(),
                    line.getEndX(),   line.getEndY());
    }

    private void setupResizeHandles() {
        startHandle.setCursor(Cursor.HAND);
        endHandle  .setCursor(Cursor.HAND);

        startHandle.setOnMousePressed(e -> {
            backupWallCoordinates();  
            e.consume();
        });

        startHandle.setOnMouseDragged(e -> {
            Point2D p = sceneToLocal(e.getSceneX(), e.getSceneY());
            line.setStartX(p.getX());
            line.setStartY(p.getY());
            syncHandlePositions();
            updateFromView();
            e.consume();
        });

        startHandle.setOnMouseReleased(e -> {

            mainController.execute(
                new ChangeWallCommand(
                    mainController.getProjectService(),
                    wall, oldStartX, oldStartY, oldEndX, oldEndY
                )
            );
            e.consume();
        });

        endHandle.addEventFilter(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);

        endHandle.setOnMousePressed(e -> {
            backupWallCoordinates();
            e.consume();
        });

        endHandle.setOnMouseDragged(e -> {
            Point2D p = sceneToLocal(e.getSceneX(), e.getSceneY());
            line.setEndX(p.getX());
            line.setEndY(p.getY());
            syncHandlePositions();
            updateFromView();
            e.consume();
        });

        endHandle.setOnMouseReleased(e -> {

            mainController.execute(
                new ChangeWallCommand(
                    mainController.getProjectService(),
                    wall, oldStartX, oldStartY, oldEndX, oldEndY
                )
            );
            e.consume();
        });

        setHandlesVisible(false);
    }

    public void setHandlesVisible(boolean v) {
        startHandle.setVisible(v);
        endHandle  .setVisible(v);
    }



    public Line getLine()      { return line; }
    public Wall getWall()      { return wall; }
    public void setWall(Wall w){ this.wall = w; syncWithModel(); }

    public double getStartX() { return line.getStartX(); }
    public double getStartY() { return line.getStartY(); }
    public double getEndX()   { return line.getEndX();   }
    public double getEndY()   { return line.getEndY();   }

    public void setStartX(double x) { line.setStartX(x); syncHandlePositions(); }
    public void setStartY(double y) { line.setStartY(y); syncHandlePositions(); }
    public void setEndX(double x)   { line.setEndX(x);   syncHandlePositions(); }
    public void setEndY(double y)   { line.setEndY(y);   syncHandlePositions(); }
}
