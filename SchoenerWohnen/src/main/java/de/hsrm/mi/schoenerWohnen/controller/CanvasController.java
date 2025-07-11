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
        NONE, SELECT, DELETE, WALL, ROOM, FLOOR, HAND
    }

    private CanvasPane canvas;
    private final MainController mainController;
    private ToolType currentTool = ToolType.NONE;
    private Node selectedNode;


    public CanvasController(CanvasPane canvas, MainController mainController) {
        this.canvas = canvas;
        this.mainController = mainController;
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
            default     -> {}
        }
    }
    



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
        double w = 300, h = 200;
        Room room = new Room(new Coordinate((int)x, (int)y), w, h);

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

        if (model instanceof FurnitureObject fo) {
            mainController.getCurrentProject()
                          .getPlanObjects()
                          .remove(fo);
            canvas.deleteNode(node);
            return;
        }

        List<RuleViolation> violations = null;
        if (model instanceof Room room) {
            violations = mainController.validateRoom(room);
        } else if (model instanceof Wall wall) {
            violations = mainController.validateWall(wall);
        }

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

        for (Floor floor : currentProject.getFloors()) {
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

            FurnitureCatalog.fromIcon(iconPath).ifPresentOrElse(meta -> {

                Coordinate pos = new Coordinate((int)ev.getX(), (int)ev.getY());
                FurnitureObject fo = new FurnitureObject(
                    meta.planPath(),
                    meta.widthCm(),
                    meta.lengthCm(),
                    meta.stackable(),
                    pos
                );
            
                Project project = mainController.getProjectService().getCurrentProject();
                project.getPlanObjects().add(fo);  // erst mal hinzufügen
            
                // Regel prüfen, bevor Möbel dargestellt wird
                List<RuleViolation> violations = new NoFurnitureOverlapRule().validate(project);
            
                if (!violations.isEmpty()) {
                    project.getPlanObjects().remove(fo); // ⚠️ wieder rausnehmen
                    showViolations(violations);         // anzeigen
                    ev.setDropCompleted(false);
                    return;
                }
            
                // Nur wenn alles okay ist – darstellen
                FurnitureNode node = new FurnitureNode(fo, mainController, meta.scale());
                makeSelectable(node); 
                canvas.getChildren().add(node);
                canvas.registerNode(node, fo);
            
                ev.setDropCompleted(true);
            
            }, () -> {
                System.err.println("⚠️  Kein Catalog-Eintrag für „" + iconPath + "“");
                ev.setDropCompleted(false);
            });

            ev.consume();
        });
    }

    /** Prüft, ob irgendein Parent des Event-Targets ein Button ist */
    private boolean isEventOnButton(MouseEvent e) {
        Node t = (Node)e.getTarget();
        while (t != null) {
            if (t instanceof Button) return true;
            t = t.getParent();
        }
        return false;
    }


} 
