package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.NoFurnitureOverlapRule;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.FurnitureCatalog;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;
import de.hsrm.mi.schoenerWohnen.gui.ToolBarPane;
import de.hsrm.mi.schoenerWohnen.gui.comp.FloorNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.FurnitureNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.RoomNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallNode;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class CanvasController {

    public enum ToolType {
        NONE, SELECT, DELETE, WALL, ROOM, FLOOR, HAND,
        DOOR, WINDOW, STECKDOSE
    }

    private CanvasPane canvas;
    private ToolBarController toolBarController;
    private final MainController mainController;

    public MainController getMainController() {
        return mainController;
    }

    private ToolType currentTool = ToolType.NONE;
    private Node selectedNode;
    private int currentFloorIndex = -1;

    public CanvasController(CanvasPane canvas, MainController mainController, ToolBarController toolBarController) {
        this.canvas = canvas;
        this.mainController = mainController;
        this.toolBarController = toolBarController;
        initDragAndDrop();

        canvas.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (!isInsideRoomNode((Node) e.getTarget())) {
                clearSelection();
            }
        });
        canvas.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            // 1) Ignoriere Klicks auf Buttons (und deren Kinder)
            if (isEventOnButton(e)) {
                return;
            }
            // 2) Sonst ganz normal weiter behandeln
            onCanvasMouseClicked(e);
        });

    }

    protected boolean isInsideRoomNode(Node node) {
        while (node != null && node != canvas) {
            if (node instanceof RoomNode)
                return true;
            node = node.getParent();
        }
        return false;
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
        // 1) Klicks auf Button nicht behandeln oder konsumieren
        if (isEventOnButton(e)) {
            return;
        }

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

    private void handleNodeClick(Node node) {
        Node original = node; // merken, falls nichts gefunden wird
        Node p = node;

        // Nur wenn node kein direkt nutzbarer Typ ist
        if (!(node instanceof RoomNode) && !(node instanceof WallNode) && !(node instanceof FurnitureNode)) {

            // Versuche RoomNode zu finden
            p = node;
            while (p != null && p != canvas && !(p instanceof RoomNode)) {
                p = p.getParent();
            }
            if (p instanceof RoomNode) {
                node = p;
            } else {
                // Versuche WallNode zu finden
                p = node;
                while (p != null && p != canvas && !(p instanceof WallNode)) {
                    p = p.getParent();
                }
                if (p instanceof WallNode) {
                    node = p;
                } else {
                    // Versuche FurnitureNode zu finden
                    p = node;
                    while (p != null && p != canvas && !(p instanceof FurnitureNode)) {
                        p = p.getParent();
                    }
                    if (p instanceof FurnitureNode) {
                        node = p;
                    } else {
                        // Nichts brauchbares gefunden – fallback
                        node = original;
                    }
                }
            }
        }

        switch (currentTool) {
            case DELETE -> deleteNodeWithValidation(node);
            case SELECT -> selectNode(node);
            default -> {
            }
        }
    }

    private void addWall(double x, double y) {
        Wall wall = new Wall(x, y, x + 100, y);
        if (!validateAndShow(wall))
            return;

        Floor currentFloor = getCurrentFloor();
        if (currentFloor != null) {
            mainController.commitWall(currentFloor, wall);
        }

        WallNode wn = new WallNode(wall, mainController);
        wn.enableLineDrag();
        makeSelectable(wn);
        canvas.getChildren().add(wn);
        canvas.registerNode(wn, wall);
    }

    private void addRoom(double x, double y) {
        double w = 300, h = 200;
        Room room = new Room(new Coordinate((int) x, (int) y), w, h);

        if (!validateAndShow(room))
            return;

        Floor currentFloor = getCurrentFloor();
        if (currentFloor != null) {
            mainController.commitRoom(currentFloor, room);
        }

        RoomNode rn = new RoomNode(room, mainController);
        makeSelectable(rn);
        canvas.getChildren().add(rn);
        canvas.registerNode(rn, room);

        for (WallNode wn : rn.getWallNodes()) {
            canvas.registerNode(wn, wn.getWall());
        }
    }

    private void addFloor(double x, double y) {
        int nextLevel = mainController.getCurrentProject().getFloors().size() + 1;
        String floorName = "Etage " + nextLevel;

        Floor floor = new Floor(floorName);
        floor.setLevel(nextLevel);
        floor.setPosition(x, y);
        mainController.commitFloor(floor);

        FloorNode floorNode = new FloorNode(floor);
        floorNode.setLayoutX(x);
        floorNode.setLayoutY(y);

        canvas.getChildren().add(floorNode);
        canvas.registerNode(floorNode, floor);
    }

    public int getCurrentFloorIndex() {
        return currentFloorIndex;
    }

    public Floor getCurrentFloor() {
        List<Floor> floors = mainController.getCurrentProject().getFloors();
        if (currentFloorIndex >= 0 && currentFloorIndex < floors.size()) {
            return floors.get(currentFloorIndex);
        }
        return null;
    }

    public void showFloor(int index) {
        Project project = mainController.getCurrentProject();
        if (index < 0 || index >= project.getFloors().size())
            return;

        currentFloorIndex = index;
        Floor floor = project.getFloors().get(index);

        canvas.getChildren().clear();
        canvas.clearModelMap();

        // Restore floor node itself
        FloorNode floorNode = new FloorNode(floor);
        floorNode.setLayoutX(floor.getX());
        floorNode.setLayoutY(floor.getY());
        floorNode.setPrefSize(floor.getWidth(), floor.getHeight());
        canvas.getChildren().add(floorNode);
        canvas.registerNode(floorNode, floor);
        canvas.setFloorName(floor.getName());

        // Rooms
        for (Room room : floor.getRooms()) {
            RoomNode rn = new RoomNode(room, mainController);
            makeSelectable(rn);
            canvas.getChildren().add(rn);
            canvas.registerNode(rn, room);
            for (WallNode wn : rn.getWallNodes()) {
                canvas.registerNode(wn, wn.getWall());
            }
        }

        // Walls
        for (Wall wall : floor.getWalls()) {
            WallNode wn = new WallNode(wall, mainController);
            wn.enableLineDrag();
            makeSelectable(wn);
            canvas.getChildren().add(wn);
            canvas.registerNode(wn, wall);
        }

        // Furniture
        for (FurnitureObject fo : floor.getFurnitureObjects()) {
            FurnitureNode node = new FurnitureNode(fo, mainController);
            makeSelectable(node);
            canvas.getChildren().add(node);
            canvas.registerNode(node, fo);
        }

        toolBarController.updateFloorNavigationButtons();
    }

    public void addAndShowNewFloor() {
        int index = mainController.getCurrentProject().getFloors().size();
        Floor newFloor = new Floor("Etage " + (index + 1));
        newFloor.setLevel(index + 1);
        newFloor.setPosition(100, 100);

        mainController.getCurrentProject().addFloor(newFloor);

        currentFloorIndex = index;

        canvas.getChildren().clear();
        canvas.clearModelMap();

        FloorNode floorNode = new FloorNode(newFloor);
        floorNode.setLayoutX(newFloor.getX());
        floorNode.setLayoutY(newFloor.getY());
        canvas.getChildren().add(floorNode);
        canvas.registerNode(floorNode, newFloor);

        canvas.setFloorName(newFloor.getName());

        if (toolBarController != null) {
            toolBarController.updateFloorNavigationButtons();
        }
    }

    private void makeSelectable(Node node) {
        node.setOnMouseClicked(e -> {
            if (currentTool != ToolType.SELECT)
                return;

            // 🔒 KLICK AUF BUTTON? NICHTS MACHEN!
            if (e.getTarget() instanceof Button)
                return;

            e.consume();

            Node eff = node;
            while (eff != null && eff != canvas
                    && !(eff instanceof RoomNode)
                    && !(eff instanceof WallNode)
                    && !(eff instanceof FurnitureNode)) {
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
            else if (node instanceof FurnitureNode fn)
                fn.showRotateButton(true);
        });

    }

    private void selectNode(Node node) {
        clearSelection();
        selectedNode = node;
        if (node instanceof RoomNode rn)
            rn.setHandlesVisible(true);
        else if (node instanceof WallNode wn)
            wn.setHandlesVisible(true);
        else if (node instanceof FurnitureNode fn)
            fn.showRotateButton(true);
    }

    private void clearSelection() {
        if (selectedNode instanceof RoomNode rn)
            rn.setHandlesVisible(false);
        else if (selectedNode instanceof WallNode wn)
            wn.setHandlesVisible(false);
        else if (selectedNode instanceof FurnitureNode fn)
            fn.showRotateButton(false);

        selectedNode = null;
    }

    private void deleteNodeWithValidation(Node node) {
        Object model = canvas.getModelMap().get(node);
        Project project = mainController.getCurrentProject();
        Floor floor = getCurrentFloor();

        if (floor == null || model == null)
            return;

        boolean deleted = false;

        if (model instanceof FurnitureObject fo) {
            deleted = floor.getFurnitureObjects().remove(fo);
        } else if (model instanceof Room room) {
            deleted = floor.getRooms().remove(room);
            floor.getWalls().removeAll(room.getWalls());
        } else if (model instanceof Wall wall) {
            deleted = floor.getWalls().remove(wall);
        }

        if (!deleted)
            return;

        List<RuleViolation> violations = project.validate().stream()
                .filter(v -> v.getInvolvedObjects().contains(model))
                .collect(Collectors.toList());

        if (!violations.isEmpty()) {
            if (model instanceof FurnitureObject fo) {
                floor.getFurnitureObjects().add(fo);
            } else if (model instanceof Room room) {
                floor.getRooms().add(room);
                floor.getWalls().addAll(room.getWalls());
            } else if (model instanceof Wall wall) {
                floor.getWalls().add(wall);
            }

            mainController.showViolations(violations);
        } else {
            canvas.deleteNode(node);
        }
    }

    private boolean validateAndShow(Object model) {
        List<RuleViolation> allViolations = mainController.validateProject();
        List<RuleViolation> relevantViolations = allViolations.stream()
                .filter(v -> v.involves(model))
                .collect(Collectors.toList());

        if (!relevantViolations.isEmpty()) {
            mainController.showViolations(relevantViolations);
            return false;
        }
        return true;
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
        canvas.getChildren().clear();
        canvas.clearModelMap();

        for (Room raum : currentProject.getRooms()) {
            RoomNode roomNode = new RoomNode(raum, mainController);
            makeSelectable(roomNode);
            canvas.getChildren().add(roomNode);
            canvas.registerNode(roomNode, raum);

            for (WallNode wallNode : roomNode.getWallNodes()) {
                canvas.registerNode(wallNode, wallNode.getWall());
            }
        }

        for (Wall wall : currentProject.getWalls()) {
            if (currentProject.getRooms().stream().anyMatch(r -> r.getWalls().contains(wall))) {
                continue;
            }
            WallNode wn = new WallNode(wall, mainController);
            wn.enableLineDrag();
            makeSelectable(wn);
            canvas.getChildren().add(wn);
            canvas.registerNode(wn, wall);
        }

    }

    private void initDragAndDrop() {
        canvas.setOnDragOver((DragEvent ev) -> {
            Dragboard db = ev.getDragboard();
            if (db.hasString()) {
                ev.acceptTransferModes(TransferMode.COPY);
            }
            ev.consume();
        });

        canvas.setOnDragDropped((DragEvent ev) -> {
            Dragboard db = ev.getDragboard();
            if (!db.hasString()) {
                ev.setDropCompleted(false);
                ev.consume();
                return;
            }

            String iconPath = db.getString();
            Floor currentFloor = getCurrentFloor();
            Project project = mainController.getCurrentProject();

            if (currentFloor == null || project == null) {
                ev.setDropCompleted(false);
                ev.consume();
                return;
            }

            FurnitureCatalog.fromIcon(iconPath).ifPresentOrElse(meta -> {
                Coordinate pos = new Coordinate((int) ev.getX(), (int) ev.getY());
                FurnitureObject fo = new FurnitureObject(
                        meta.planPath(),
                        meta.widthCm(),
                        meta.lengthCm(),
                        meta.stackable(),
                        pos);

                // Temporarily add to floor
                mainController.commitFurniture(currentFloor, fo);

                // Validate the updated project
                List<RuleViolation> violations = project.validate();

                if (!violations.isEmpty()) {
                    currentFloor.getFurnitureObjects().remove(fo); // rollback
                    showViolations(violations);
                    ev.setDropCompleted(false);
                    return;
                }

                // Add node to canvas
                FurnitureNode node = new FurnitureNode(fo, mainController);
                makeSelectable(node);
                canvas.getChildren().add(node);
                canvas.registerNode(node, fo);

                ev.setDropCompleted(true);

            }, () -> {
                System.err.println("⚠️ Kein Catalog-Eintrag für „" + iconPath + "“");
                ev.setDropCompleted(false);
            });

            ev.consume();
        });
    }

    /** Prüft, ob irgendein Parent des Event-Targets ein Button ist */
    private boolean isEventOnButton(MouseEvent e) {
        Node t = (Node) e.getTarget();
        while (t != null) {
            if (t instanceof Button)
                return true;
            t = t.getParent();
        }
        return false;
    }

    public void setToolBarController(ToolBarController toolBarController) {
        this.toolBarController = toolBarController;
    }

}
