package de.hsrm.mi.schoenerWohnen.gui.comp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.WallObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.MoveRoomCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.ResizeRoomCommand;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class RoomNode extends Pane {

    private final Room room;
    private final MainController mainController;
    private final WallNode[] wn = new WallNode[4]; // N, E, S, W
    private final Circle[] handle = new Circle[4];
    private final Map<FurnitureObject, Coordinate> furnitureBackup = new HashMap<>();
    private final Map<WallObject, Double> wallObjectBackup = new HashMap<>();

    private double dragStartX, dragStartY;
    private double oldDragStartX, oldDragStartY;
    double dx, dy;
    private boolean dragging = false;
    private double oldLeft, oldTop, oldRight, oldBottom;


    public RoomNode(Room room, MainController mainController) {
        this.room = room;
        this.mainController = mainController;
        setPickOnBounds(false);


        List<Wall> walls = room.getWalls();
        for (int i = 0; i < 4; i++) {
            wn[i] = new WallNode(walls.get(i), mainController);
        }

        for (int i = 0; i < 4; i++) {
            handle[i] = createHandle();
        }

        syncHandlePositions();
        setHandlesVisible(false);

        getChildren().addAll(wn);
        getChildren().addAll(handle);

        setupResize();
        setupDragForWalls();
    }

    private Circle createHandle() {
        Circle c = new Circle(6, Color.RED);
        c.setStroke(Color.BLACK);
        c.setCursor(Cursor.HAND);
        c.addEventFilter(MouseEvent.MOUSE_CLICKED, MouseEvent::consume);
        return c;
    }

    public void setHandlesVisible(boolean v) {
        for (Circle c : handle) c.setVisible(v);
    }

    private void syncHandlePositions() {
        handle[0].setCenterX(midX(wn[0]));
        handle[0].setCenterY(wn[0].getStartY());

        handle[2].setCenterX(midX(wn[2]));
        handle[2].setCenterY(wn[2].getStartY());

        handle[3].setCenterX(wn[3].getStartX());
        handle[3].setCenterY(midY(wn[3]));

        handle[1].setCenterX(wn[1].getStartX());
        handle[1].setCenterY(midY(wn[1]));
    }

    private double midX(WallNode w) { return (w.getStartX() + w.getEndX()) * 0.5; }
    private double midY(WallNode w) { return (w.getStartY() + w.getEndY()) * 0.5; }

    private void setupResize() {
        for (int i = 0; i < 4; i++) {
            final int index = i;
            handle[i].setOnMousePressed(e -> backupRoomCoordinates());

            handle[i].setOnMouseDragged(e -> {
                double x = e.getSceneX(), y = e.getSceneY();
                switch (index) {
                    case 0 -> room.resize(Double.NaN, y, null, null);
                    case 2 -> room.resize(Double.NaN, null, null, y);
                    case 3 -> room.resize(x, null, null, null);
                    case 1 -> room.resize(Double.NaN, null, x, null);
                }
                syncWallsAndHandles();
            });

            handle[i].setOnMouseReleased(e -> {
                if (!isRoomValid()) {
                    restoreRoomCoordinates();
                    syncWallsAndHandles();
                } else {
                mainController.execute(
                  new ResizeRoomCommand(
                    mainController.getProjectService(),
                    room, oldLeft, oldTop, oldRight, oldBottom
                  )
                );
                syncWallsAndHandles();
                e.consume();
            }
            e.consume();
        });
        }
    }


    private void setupDragForWalls() {
        for (WallNode w : wn) {
            w.setOnMousePressed(e -> {
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
                backupRoomCoordinates();
                backupFurniturePositions();
                backupWallObjectOffsets();
                dragging = false;
                e.consume();

            });

            w.setOnMouseDragged(e -> {
                dragging = true;
                dx = e.getSceneX() - dragStartX;
                dy = e.getSceneY() - dragStartY;
                room.move(dx, dy);
                moveFurnitureInRoom(room, dx, dy); 
                moveWallObjectsInRoom(room);
                syncWallsAndHandles();
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
                e.consume();
            });

            w.setOnMouseReleased(e -> {
                if (!dragging) {
                    e.consume();
                    return;
                }

                double totalDx = room.getLeft() - oldLeft;
                double totalDy = room.getTop()  - oldTop;

                if (!isRoomValid()) {
                    restoreRoomCoordinates();
                    restoreFurniturePositions();
                    restoreWallObjectOffsets();
                    syncWallsAndHandles();

                } else {
                    mainController.execute(new MoveRoomCommand(
                        mainController.getProjectService(),
                        room,
                        totalDx, totalDy
                    ));

                    syncWallsAndHandles();
                    e.consume();
                }
                
            });
        }
    }

    private void moveFurnitureInRoom(Room room, double dx, double dy) {
        for (FurnitureObject f : room.getFurnitureObjects()) {
            Coordinate p = f.getPosition();
            f.setPosition(new Coordinate(p.getX() + (int) dx,
                                        p.getY() + (int) dy));
            mainController.refreshNode(f);
        }
    }

    private void moveWallObjectsInRoom(Room room) {
        for (WallObject wo : room.getWallObjects()) {
            mainController.refreshNode(wo);
        }
    }


    private void backupRoomCoordinates() {
        oldLeft = room.getLeft();
        oldTop = room.getTop();
        oldRight = room.getRight();
        oldBottom = room.getBottom();
    }


    private void restoreRoomCoordinates() {
        room.resize(oldLeft, oldTop, oldRight, oldBottom);
    }

    private void backupFurniturePositions() {
        furnitureBackup.clear();
        for (FurnitureObject f : room.getFurnitureObjects()) {
            Coordinate pos = f.getPosition();
            furnitureBackup.put(f, new Coordinate(pos.getX(), pos.getY()));
        }
    }

    private void restoreFurniturePositions() {
        for (Map.Entry<FurnitureObject, Coordinate> entry : furnitureBackup.entrySet()) {
            entry.getKey().setPosition(entry.getValue());
            mainController.refreshNode(entry.getKey());
        }
    }

    private void backupWallObjectOffsets() {
        wallObjectBackup.clear();
        for (WallObject wo : room.getWallObjects()) {
            wallObjectBackup.put(wo, wo.getOffset());
        }
    }

    private void restoreWallObjectOffsets() {
        for (Map.Entry<WallObject, Double> entry : wallObjectBackup.entrySet()) {
            entry.getKey().setOffset(entry.getValue());
            mainController.refreshNode(entry.getKey());
        }
    }


    private boolean isRoomValid() {
        Floor floor = mainController.getProjectService()
                            .getCurrentProject()
                            .getFloors()
                            .stream()
                            .filter(f -> f.getRooms().contains(room))
                            .findFirst()
                            .orElse(null);

        List<RuleViolation> violations = new ArrayList<>(mainController.validateRoom(room, floor));

        if (floor != null && !isInside(floor, room)) {
            violations.add(new RuleViolation("Raum liegt außerhalb der Etage", room));
        }

        if (!violations.isEmpty()) {
            mainController.showViolations(violations);
            return false;
        }
        return true;
    }

    public static boolean isInside(Floor floor, Room room) {
        return room.getLeft()   >= floor.getX() &&
            room.getTop()    >= floor.getY() &&
            room.getRight()  <= floor.getX() + floor.getWidth() &&
            room.getBottom() <= floor.getY() + floor.getHeight();
    }



    private void syncWallsAndHandles() {
        for (WallNode w : wn) w.syncWithModel();
        syncHandlePositions();

    }

    public void refreshFromModel() {
        List<Wall> mw = room.getWalls();
        for (int i = 0; i < 4; i++) {
            if (wn[i].getWall() != mw.get(i)) {
                wn[i].setWall(mw.get(i));
            }
        }
        syncWallsAndHandles();
    }

    public WallNode[] getWallNodes() { return wn; }
    public Room getRoom() { return room; }


}
