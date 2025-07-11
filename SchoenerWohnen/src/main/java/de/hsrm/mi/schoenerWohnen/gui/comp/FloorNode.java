package de.hsrm.mi.schoenerWohnen.gui.comp;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class FloorNode extends Pane {

    private final Floor floor;
    private final Rectangle rectangle;
    private final Circle resizeHandle;

    private double dragStartX, dragStartY;
    private double originalWidth, originalHeight;

    public FloorNode(Floor floor) {
        this.floor = floor;

        double width = floor.getWidth() > 0 ? floor.getWidth() : 300;
        double height = floor.getHeight() > 0 ? floor.getHeight() : 200;

        rectangle = new Rectangle(width, height, Color.LIGHTGRAY);
        rectangle.setStroke(Color.DARKGRAY);
        rectangle.setStrokeWidth(1.5);
        getChildren().add(rectangle);

        resizeHandle = new Circle(6, Color.DARKRED);
        resizeHandle.setStroke(Color.BLACK);
        resizeHandle.setCursor(Cursor.SE_RESIZE);
        getChildren().add(resizeHandle);

        setLayoutX(floor.getX());
        setLayoutY(floor.getY());

        updateLayout();
        setupDragging();
        setupResizing();
    }

    private void updateLayout() {
        rectangle.setX(0);
        rectangle.setY(0);
        resizeHandle.setCenterX(rectangle.getWidth());
        resizeHandle.setCenterY(rectangle.getHeight());
    }

    private void setupDragging() {
        setOnMousePressed(e -> {
            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            e.consume();
        });

        setOnMouseDragged(e -> {
            double dx = e.getSceneX() - dragStartX;
            double dy = e.getSceneY() - dragStartY;
            setLayoutX(getLayoutX() + dx);
            setLayoutY(getLayoutY() + dy);
            floor.setPosition(getLayoutX(), getLayoutY());
            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            e.consume();
        });
    }

    private void setupResizing() {
        resizeHandle.setOnMousePressed(e -> {
            originalWidth = rectangle.getWidth();
            originalHeight = rectangle.getHeight();
            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            e.consume();
        });

        resizeHandle.setOnMouseDragged(e -> {
            double dx = e.getSceneX() - dragStartX;
            double dy = e.getSceneY() - dragStartY;
            double newWidth = Math.max(100, originalWidth + dx);
            double newHeight = Math.max(100, originalHeight + dy);
            rectangle.setWidth(newWidth);
            rectangle.setHeight(newHeight);
            resizeHandle.setCenterX(newWidth);
            resizeHandle.setCenterY(newHeight);
            floor.setSize(newWidth, newHeight);
            e.consume();
        });
    }

}
