package de.hsrm.mi.schoenerWohnen.gui.comp;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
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
    private double dragStartX, dragStartY;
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
        for (Circle c : handle)
            c.setVisible(v);
    }

    private void syncHandlePositions() {
        handle[0].setCenterX(midX(wn[0])); // Top
        handle[0].setCenterY(wn[0].getStartY());

        handle[2].setCenterX(midX(wn[2])); // Bottom
        handle[2].setCenterY(wn[2].getStartY());

        handle[3].setCenterX(wn[3].getStartX()); // Left
        handle[3].setCenterY(midY(wn[3]));

        handle[1].setCenterX(wn[1].getStartX()); // Right
        handle[1].setCenterY(midY(wn[1]));
    }

    private double midX(WallNode w) {
        return (w.getStartX() + w.getEndX()) * 0.5;
    }

    private double midY(WallNode w) {
        return (w.getStartY() + w.getEndY()) * 0.5;
    }

    private void setupResize() {
        for (int i = 0; i < 4; i++) {
            final int index = i;

            handle[i].setOnMousePressed(e -> backupRoomCoordinates());

            handle[i].setOnMouseDragged(e -> {
                double x = e.getSceneX(), y = e.getSceneY();
                switch (index) {
                    case 0 -> room.resize(Double.NaN, y, null, null); // Top
                    case 2 -> room.resize(Double.NaN, null, null, y); // Bottom
                    case 3 -> room.resize(x, null, null, null); // Left
                    case 1 -> room.resize(Double.NaN, null, x, null); // Right
                }
                syncWallsAndHandles();
                e.consume();
            });

            handle[i].setOnMouseReleased(e -> {
                if (!isRoomValid()) {
                    restoreRoomCoordinates();
                } else {
                    mainController.execute(new ResizeRoomCommand(
                            mainController.getProjectService(),
                            room, oldLeft, oldTop, oldRight, oldBottom));
                }
                syncWallsAndHandles();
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
                dragging = false;
                e.consume();
            });

            w.setOnMouseDragged(e -> {
                dragging = true;
                double dx = e.getSceneX() - dragStartX;
                double dy = e.getSceneY() - dragStartY;
                room.move(dx, dy);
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
                double totalDy = room.getTop() - oldTop;

                if (!isRoomValid()) {
                    restoreRoomCoordinates();
                } else {
                    mainController.execute(new MoveRoomCommand(
                            mainController.getProjectService(), room, totalDx, totalDy));
                }
                syncWallsAndHandles();
                e.consume();
            });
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

    private boolean isRoomValid() {
        List<RuleViolation> violations = mainController.validateProject();
        if (!violations.isEmpty()) {
            showViolations(violations);
            return false;
        }
        return true;
    }

    private void syncWallsAndHandles() {
        for (WallNode w : wn)
            w.syncWithModel();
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

    public WallNode[] getWallNodes() {
        return wn;
    }

    public Room getRoom() {
        return room;
    }

    private void showViolations(List<RuleViolation> violations) {
        if (violations.isEmpty())
            return;

        String msg = violations.stream()
                .map(RuleViolation::getMessage)
                .distinct()
                .map(m -> " - " + m)
                .collect(Collectors.joining("\n"));

        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.WARNING);
        alert.setTitle("Regelverletzung");
        alert.setHeaderText("Ungültige Raumposition");
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
