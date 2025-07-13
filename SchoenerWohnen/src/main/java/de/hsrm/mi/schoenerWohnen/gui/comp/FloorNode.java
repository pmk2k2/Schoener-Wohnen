package de.hsrm.mi.schoenerWohnen.gui.comp;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;
import javafx.scene.Cursor;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class FloorNode extends Pane {

    private final Floor floor;
    private final Rectangle rectangle;
    private final Circle resizeHandle;
    private final MainController mainController;


    private double dragStartX, dragStartY;
    private double originalWidth, originalHeight;
    private boolean dragging = false;     // <-- добавляем поле


    public FloorNode(Floor floor, MainController mainController) {
        this.floor = floor;
        this.mainController = mainController;


        double width = floor.getWidth() > 0 ? floor.getWidth() : 300;
        double height = floor.getHeight() > 0 ? floor.getHeight() : 200;

        rectangle = new Rectangle(width, height, Color.LIGHTGRAY);
        rectangle.setStroke(Color.DARKGRAY);
        rectangle.setStrokeWidth(1.5);
        getChildren().add(rectangle);
        rectangle.setMouseTransparent(true);
        setPickOnBounds(true); 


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

    /**  Драг-энд-дроп всей этажной плоскости.
 *  ▫ Передвигаем сам FloorNode + все связанные модели (комнаты/стены/мебель).
 *  ▫ ПЕРЕРИСОВКУ (mainController.refreshFloor()) вызываем ТОЛЬКО на
 *    RELEASE – так перемещать этаж будет легко и без «тормозов».             */
    private void setupDragging() {

        setOnMousePressed(e -> {                      // ▶️ старт
            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            dragging   = false;            // каждый раз заново
        });

        setOnMouseDragged(e -> {                     // 🟢 во время перемещения
            double dx = e.getSceneX() - dragStartX;
            double dy = e.getSceneY() - dragStartY;
            if (dx == 0 && dy == 0) return;

            dragging = true; 

            /* 1. сам прямоугольник этажа */
            setLayoutX(getLayoutX() + dx);
            setLayoutY(getLayoutY() + dy);
            floor.setPosition(getLayoutX(), getLayoutY());

            /* 2. модельные объекты на этаже */
            for (Room r : floor.getRooms()) { 
                r.move(dx, dy);
                for (PlanObject fo :  r.getPlanObjects()) {
                Coordinate p = fo.getPosition();
                fo.setPosition(new Coordinate(p.getX() + (int) dx,
                                            p.getY() + (int) dy));
                                            
            }
            }           
            for (Wall w : floor.getWalls())           w.update(
                    w.getStartX() + dx, w.getStartY() + dy,
                    w.getEndX()   + dx, w.getEndY()   + dy);

            

            /* 3. лёгкий сдвиг соответствующих узлов-детей на Canvas.
                (GUI-обёртки RoomNode/FurnitureNode уже висят на том же
                родительском Pane, поэтому просто «тянем» их вместе)           */
            getParent().getChildrenUnmodifiable().forEach(n -> {
                Object m = ((CanvasPane) getParent()).getModelMap().get(n);
                if (m == null) return;
                if (floor.getRooms().contains(m) ||
                    floor.getFurnitureObjects().contains(m)) {
                    n.setLayoutX(n.getLayoutX() + dx);
                    n.setLayoutY(n.getLayoutY() + dy);
                }
            });

            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            e.consume();
        });

        setOnMouseReleased(e -> {
            if (dragging) {
                /* heavy refresh один раз по окончании real drag */
                mainController.refreshFloor();
                e.consume();               // не нужен MouseClicked при drag
            }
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
