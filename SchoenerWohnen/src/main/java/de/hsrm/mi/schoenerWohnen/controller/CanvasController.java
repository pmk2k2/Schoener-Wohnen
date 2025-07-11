package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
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

    public enum ToolType {
        NONE, SELECT, DELETE, WALL, ROOM, FLOOR, HAND
    }

    private CanvasPane canvas;
    private final MainController mainController;
    private ToolType currentTool = ToolType.NONE;
    private Node selectedNode;

    public CanvasController(CanvasPane canvas, MainController mainController) {
        this.canvas = canvas;
        this.mainController = mainController;

        canvas.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (!isInsideRoomNode((Node) e.getTarget())) {
                clearSelection();
            }
        });
        canvas.addEventFilter(MouseEvent.MOUSE_CLICKED, this::onCanvasMouseClicked);
    }

    public void setTool(ToolType tool) {
        this.currentTool = tool;

        switch (tool) {
            case HAND -> canvas.setCursor(Cursor.HAND);
            case SELECT -> canvas.setCursor(Cursor.DEFAULT);
            default -> canvas.setCursor(Cursor.DEFAULT);
        }

        clearSelection();
    }

    private void onCanvasMouseClicked(MouseEvent e) {
        Node tgt = (Node) e.getTarget();
        double x = e.getX(), y = e.getY();

        if (tgt == canvas) {
            switch (currentTool) {
                case SELECT -> clearSelection();
                case WALL -> addWall(x, y);
                case ROOM -> addRoom((int) x, (int) y);
                case FLOOR -> addFloor(x, y);
                default -> {
                }
            }
        } else {
            handleNodeClick(tgt);
        }
        e.consume();
    }

    /* ===== Node‑Klick ========================================= */
    private void handleNodeClick(Node node) {
        // 1) Если это клик по стене или её ручке — выбираем прямо её
        Node p = node;

        // 2) Иначе, если это что-то внутри комнаты, но не стена — выбираем RoomNode
        if (!(node instanceof RoomNode)) {
            p = node;
            while (p != null && p != canvas && !(p instanceof RoomNode)) {
                p = p.getParent();
            }
            if (p instanceof RoomNode) {
                node = p;
            } else if (!(node instanceof WallNode)) {
                p = node;
                while (p != null && p != canvas) {
                    if (p instanceof WallNode) {
                        node = p; // выбрали WallNode
                        break;
                    }
                    p = p.getParent();
                }
            }
        }

        // дальше — как было
        switch (currentTool) {
            case DELETE -> deleteNodeWithValidation(node);
            case SELECT -> selectNode(node);
            default -> {
            }
        }
    }

    /*
     * ------------------------------------------------------------
     * Erstellen von Elementen
     * ------------------------------------------------------------
     */
    private void addWall(double x, double y) {
        Wall wall = new Wall(x, y, x + 100, y);
        if (!validateAndShow(wall))
            return;
        mainController.commitWall(wall);

        WallNode wn = new WallNode(wall, mainController);
        wn.enableLineDrag();
        makeSelectable(wn);
        canvas.getChildren().add(wn);
        canvas.registerNode(wn, wall);
    }

    private void addRoom(double x, double y) {
        double w = 150, h = 100;
        Room room = new Room(new Coordinate((int) x, (int) y), w, h);

        if (!validateAndShow(room))
            return;
        mainController.commitRoom(room);

        RoomNode rn = new RoomNode(room, mainController);
        makeSelectable(rn);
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
            if (currentTool != ToolType.SELECT)
                return;
            e.consume();

            // find effective RoomNode or WallNode
            Node eff = node;
            while (eff != null && eff != canvas
                    && !(eff instanceof RoomNode)
                    && !(eff instanceof WallNode)) {
                eff = eff.getParent();
            }
            if (selectedNode != null && selectedNode != eff) {
                clearSelection();
            }
            selectedNode = eff;
            if (eff instanceof RoomNode rn)
                rn.setHandlesVisible(true);
            else if (eff instanceof WallNode wn)
                wn.setHandlesVisible(true);

            // Cursor bleibt Default – Drag machen RoomNode/WallNode selbst
        });
    }

    private void selectNode(Node node) {
        clearSelection();
        selectedNode = node;
        if (node instanceof RoomNode rn)
            rn.setHandlesVisible(true);
        else if (node instanceof WallNode wn)
            wn.setHandlesVisible(true);
    }

    private void clearSelection() {
        if (selectedNode instanceof RoomNode rn)
            rn.setHandlesVisible(false);
        else if (selectedNode instanceof WallNode wn)
            wn.setHandlesVisible(false);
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
        if (model instanceof Room r)
            violations = mainController.removeRoom(r);
        else if (model instanceof Wall w)
            violations = mainController.removeWall(w);

        if (violations == null)
            return;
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
            if (node instanceof RoomNode)
                return true;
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

    public void setCanvasPane(CanvasPane canvas) {
        this.canvas = canvas;
    }

    public void setProject(Project currentProject) {
        // 1) Altes löschen: sowohl grafische Nodes als auch Model-Mapping
        canvas.getChildren().clear();
        canvas.clearModelMap();

        // 2) Alle Räume neu rendern
        for (Room raum : currentProject.getRooms()) {
            RoomNode roomNode = new RoomNode(raum, mainController);
            makeSelectable(roomNode);
            canvas.getChildren().add(roomNode);
            canvas.registerNode(roomNode, raum);

            // Wände innerhalb des Raums
            for (WallNode wallNode : roomNode.getWallNodes()) {
                canvas.registerNode(wallNode, wallNode.getWall());
            }
        }

        // 3) (Optional) Böden rendern, z.B.:
        for (Floor floor : currentProject.getFloors()) {
            // analog: FloorNode floorNode = new FloorNode(floor);
            // makeSelectable, add, register...
        }
    }

}