package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;
import de.hsrm.mi.schoenerWohnen.gui.comp.RoomNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallNode;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;


public class CanvasController {

    /* ------------------------------------------------------------
       Werkzeug-Typen
       ------------------------------------------------------------ */
    public enum ToolType { NONE, SELECT, HAND, DELETE, WALL, ROOM, FLOOR }

    /* ------------------------------------------------------------
       Felder
       ------------------------------------------------------------ */
    private final CanvasPane canvas;
    private final MainController mainController;
    private ToolType currentTool = ToolType.NONE;
    private Node selectedNode;          // aktuell selektiertes UI-Element

    private double dragStartX, dragStartY; // für HAND-Tool-Drag

    /* ------------------------------------------------------------
       Konstruktor – richtet globale Listener auf dem Canvas ein
       ------------------------------------------------------------ */
     public CanvasController(CanvasPane canvas, MainController mainController) {
        this.canvas = canvas;
        this.mainController = mainController;

        /* 1)   Globale Deselektion: Klick außerhalb eines RoomNode ➞ Auswahl weg */
        canvas.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (!isInsideRoomNode((Node) e.getTarget())) {
                clearSelection();
            }
        });

        /* 2)   Einheitliches Klick‑Handling */
        canvas.addEventFilter(MouseEvent.MOUSE_CLICKED, this::onCanvasMouseClicked);


    }

    /* ------------------------------------------------------------
       Öffentliche API
       ------------------------------------------------------------ */
    public void setTool(ToolType tool) {
        if (tool != ToolType.SELECT) clearSelection();
        this.currentTool = tool;
        canvas.setCursor(tool == ToolType.HAND ? Cursor.MOVE : Cursor.DEFAULT);
    }


    private Room getRoomForNode(Node n) {
        while (n != null && n != canvas && !(n instanceof RoomNode)) {
            n = n.getParent();
        }
        if (n instanceof RoomNode) {
            Object m = canvas.getModelMap().get(n);
            return (m instanceof Room r) ? r : null;
        }
        return null;
    }


    /* ------------------------------------------------------------
       Haupt-Klickroutine
       ------------------------------------------------------------ */
    private void onCanvasMouseClicked(MouseEvent e) {
        Node tgt = (Node) e.getTarget();
        double x = e.getX(), y = e.getY();

        if (tgt == canvas) {
            handleBackgroundClick(x, y);
        } else {
            handleNodeClick(tgt);
        }
        e.consume();
    }

    /* ===== Hintergrund‑Klick ================================== */
    private void handleBackgroundClick(double x, double y) {
        switch (currentTool) {
            case SELECT -> clearSelection();
            case WALL   -> addWall(x, y);
            case ROOM   -> addRoom((int) x, (int) y);
            case FLOOR  -> addFloor(x, y);
            default     -> {}
        }
    }

    /* ===== Node‑Klick ========================================= */
    private void handleNodeClick(Node node) {
        /*
         * Wenn auf eine Wand (oder deren untergeordnete Nodes) geklickt wurde,
         * wollen wir den zugehörigen RoomNode selektieren, damit die
         * Resize‑Griffe sichtbar werden.
         */
        if (!(node instanceof RoomNode)) {
            Node p = node;
            while (p != null && !(p instanceof RoomNode) && p != canvas) {
                p = p.getParent();
            }
            if (p instanceof RoomNode) {
                node = p; // RoomNode gefunden → als Selektionsziel setzen
            }
        }

        switch (currentTool) {
            case DELETE -> deleteNodeWithValidation(node);
            case SELECT -> selectNode(node);
            case HAND   -> {/* Drag wird von makeSelectable() behandelt */}
            default     -> {}
        }
    }


    /* ------------------------------------------------------------
       Erstellen von Elementen
       ------------------------------------------------------------ */
    private void addWall(double x, double y) {
        Wall wall = new Wall(x, y, x + 100, y);
        if (!validateAndShow(wall)) return;
        mainController.commitWall(wall);

        WallNode wn = new WallNode(wall);
        makeSelectable(wn);
        canvas.getChildren().add(wn);
        canvas.registerNode(wn, wall);
    }

    private void addRoom(double x, double y) {
        double w = 150, h = 100;
        Room room = new Room(new Coordinate((int)x, (int)y), w, h);

        if (!validateAndShow(room)) return;
        mainController.commitRoom(room);

        RoomNode rn = new RoomNode(room);
        makeSelectable(rn); // NUR Auswahl, Cursor, Sichtbarkeit
        canvas.getChildren().add(rn);
        canvas.registerNode(rn, room);

        for (WallNode wn : rn.getWallNodes()) {
            canvas.registerNode(wn, wn.getWall());
        }
    }


    private void addFloor(double x, double y) {
        Rectangle floor = new Rectangle(x, y, 300, 200);
        floor.setFill(Color.LIGHTGRAY);
        floor.setStroke(Color.DARKGRAY);
        floor.setStrokeWidth(1.5);
        makeSelectable(floor);
        canvas.getChildren().add(floor);
        canvas.registerNode(floor, null);
    }


    private void makeSelectable(Node node) {
        node.setOnMouseClicked(e -> {
            e.consume();
            if (currentTool == ToolType.DELETE) {
                canvas.getChildren().remove(node);
                if (node == selectedNode) selectedNode = null;
                return;
            }
            if (selectedNode != null && selectedNode != node) {
                unselectCurrent();
            }
            selectedNode = node;
            if (node instanceof RoomNode room) {
                room.setHandlesVisible(true);
            }
            node.setCursor(Cursor.MOVE);
        });

        node.setOnMousePressed(e -> {
            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
        });

        node.setOnMouseDragged(e -> {
            if (currentTool != ToolType.HAND) return;

            double dx = e.getSceneX() - dragStartX;
            double dy = e.getSceneY() - dragStartY;

            if (node instanceof WallNode wallNode) {
                wallNode.setStartX(wallNode.getStartX() + dx);
                wallNode.setStartY(wallNode.getStartY() + dy);
                wallNode.setEndX(wallNode.getEndX() + dx);
                wallNode.setEndY(wallNode.getEndY() + dy);
                wallNode.updateFromView();
            } else if (!(node instanceof RoomNode)) {
                node.setLayoutX(node.getLayoutX() + dx);
                node.setLayoutY(node.getLayoutY() + dy);
            }

            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            e.consume();
        });
    }

    private void unselectCurrent() {
        if (selectedNode instanceof RoomNode room) {
            room.setHandlesVisible(false);
        }
        selectedNode = null;
    }

    private void selectNode(Node node) {
        clearSelection();
        selectedNode = node;
        if (node instanceof RoomNode rn) rn.setHandlesVisible(true);
    }

    private void clearSelection() {
        if (selectedNode instanceof RoomNode rn) rn.setHandlesVisible(false);
        selectedNode = null;
    }

    public void deleteSelected() {
        if (selectedNode != null) {
            deleteNodeWithValidation(selectedNode);
            clearSelection();
        }
    }

    private void deleteNodeWithValidation(Node node) {
        Object model = canvas.getModelMap().get(node);
        List<RuleViolation> violations = null;
        if (model instanceof Room r) violations = mainController.removeRoom(r);
        else if (model instanceof Wall w) violations = mainController.removeWall(w);

        if (violations == null) return; 
        if (violations.isEmpty()) {
            canvas.deleteNode(node);
        } else {
            showViolations(violations);
        }
    }


    private boolean validateAndShow(Object model) {
        List<RuleViolation> violations = (model instanceof Room room)
                ? mainController.validateRoom(room)
                : (model instanceof Wall wall)
                ? mainController.validateWall(wall)
                : List.of();
        if (!violations.isEmpty()) {
            showViolations(violations);
            return false;
        }
        return true;
    }

    private boolean isInsideRoomNode(Node node) {
        while (node != null && node != canvas) {
            if (node instanceof RoomNode) return true;
            node = node.getParent();
        }
        return false;
    }

    private void showViolations(List<RuleViolation> violations) {
        String msg = violations.stream()
                .map(RuleViolation::getMessage)
                .collect(Collectors.joining("\n"));
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Regelverletzung");
        alert.setHeaderText("Folgende Probleme wurden erkannt:");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void refreshAllRoomNodes() {
        for (Node n : canvas.getChildren()) {
            if (n instanceof RoomNode rn) {
                rn.refreshFromModel();

                /* ❹: Model-Mapping aktualisieren, damit DELETE etc. wieder passen */
                WallNode[] wns = rn.getWallNodes();
                List<Wall>  ws = rn.getRoom().getWalls();
                for (int i = 0; i < 4; i++) {
                    canvas.registerNode(wns[i], ws.get(i));   // überschreibt alten Eintrag
                }
            }
        }
    }

} 