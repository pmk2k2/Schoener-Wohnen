package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.WallObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.FurnitureCatalog;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;
import de.hsrm.mi.schoenerWohnen.gui.comp.FurnitureNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.RoomNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallObjectNode;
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

    public enum ToolType { NONE, SELECT, DELETE, WALL, ROOM, FLOOR, HAND, DOOR, WINDOW, SOCKET }

    private CanvasPane canvas;
    

    private final MainController mainController;
    private ToolType currentTool = ToolType.NONE;
    private Node selectedNode;
    private WallObject.Type pendingWallObjectType = null;


    /* -------------------------------------------------------------- */

    public CanvasController(CanvasPane canvas, MainController mainController) {
        this.canvas = canvas;
        this.mainController = mainController;
        initDragAndDrop();

        canvas.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (!isInsideRoomNode((Node) e.getTarget()) && !isEventOnButton(e)) {
                clearSelection();
            }
        });
        canvas.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> {
            if (isEventOnButton(e)) return;     // Button-Klicks ignorieren
            onCanvasMouseClicked(e);
        });
    }

    /* -------------------------------------------------------------- */
    public CanvasPane getCanvas() {
            return canvas;
        }
        
    public void setTool(ToolType tool) {
        this.currentTool = tool;
        canvas.setCursor(tool == ToolType.HAND ? Cursor.HAND : Cursor.DEFAULT);
        clearSelection();
    }

    /* -------------------------------------------------------------- */

    private void onCanvasMouseClicked(MouseEvent e) {
        if (isEventOnButton(e)) return;

        Node tgt = (Node) e.getTarget();
        double x = e.getX(), y = e.getY();

        if (isWallObjectTool(currentTool)) {
            handleWallObjectClick(tgt, x, y);
        } else if (tgt == canvas) {
            handleCanvasClick(x, y);
        } else {
            handleNodeClick(tgt);
        }

        e.consume();
    }

    private boolean isWallObjectTool(ToolType tool) {
        return tool == ToolType.DOOR || tool == ToolType.WINDOW || tool == ToolType.SOCKET;
    }

    private void handleCanvasClick(double x, double y) {
        switch (currentTool) {
            case SELECT -> clearSelection();
            case WALL   -> addWall(x, y);
            case ROOM   -> addRoom((int) x, (int) y);
            case FLOOR  -> addFloor(x, y);
            default     -> {}
        }
    }

    private void handleWallObjectClick(Node tgt, double x, double y) {
        WallNode wallNode = findWallNode(tgt);
        if (wallNode == null) {
            showError("Bitte auf eine Wand klicken, um ein Wandobjekt zu platzieren.");
            return;
        }

        Wall wall = wallNode.getWall();

        if (currentTool == ToolType.SOCKET) {
            showComingSoon();
            return;
        }

        WallObject.Type type = switch (currentTool) {
            case DOOR -> WallObject.Type.DOOR;
            case WINDOW -> WallObject.Type.WINDOW;
            default -> null;
        };

        if (type == null) return;

        double offset = computeOffsetAlongWall(wall, x, y);
        WallObject obj = new WallObject("Wandobjekt", 60, new Coordinate((int) x, (int) y), type);
        obj.setWallId(wall.getId());
        obj.setWall(wall);               // <<< DAS FEHLTE
        obj.setOffset(offset); 

        mainController.commitFurniture(obj);
        if (!validateAndShow(obj)) {
            mainController.removePlanObjekte(obj);
            return;
        }

        WallObjectNode node = new WallObjectNode(obj, mainController);
        makeSelectable(node);
        canvas.getChildren().add(node);
        canvas.registerNode(node, obj);
        
    }






    /* -------------------------------------------------------------- */
    // Auswahl-/Lösch-Routing --------------------------------------------------

    private void handleNodeClick(Node node) {
        Node original = node;
        Node p = node;

        if (!(node instanceof RoomNode) &&
            !(node instanceof WallNode) &&
            !(node instanceof FurnitureNode) &&
            !(node instanceof WallObjectNode)) {

            // Room suchen
            p = node;
            while (p != null && p != canvas && !(p instanceof RoomNode)) p = p.getParent();
            if (p instanceof RoomNode) node = p; else {
                // Wall suchen
                p = original;
                while (p != null && p != canvas && !(p instanceof WallNode)) p = p.getParent();
                if (p instanceof WallNode) node = p; else {
                    // Furniture suchen
                    p = original;
                    while (p != null && p != canvas && !(p instanceof FurnitureNode)) p = p.getParent();
                    if (p instanceof FurnitureNode) node = p; else {
                        // WallObject suchen
                        p = original;
                        while (p != null && p != canvas && !(p instanceof WallObjectNode)) p = p.getParent();
                        if (p instanceof WallObjectNode) node = p;
                        else node = original; // fallback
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

    /* -------------------------------------------------------------- */
    // Erstellung neuer Elemente -------------------------------------------

    private void addWall(double x, double y) {
        Wall wall = new Wall(x, y, x + 100, y);
        if (!validateAndShow(wall)) return;
        mainController.commitWall(wall);

        WallNode wn = new WallNode(wall, mainController);
        wn.enableLineDrag();
        makeSelectable(wn);
        canvas.getChildren().add(wn);
        canvas.registerNode(wn, wall);
    }

    private void addRoom(double x, double y) {
        Room room = new Room(new Coordinate((int) x, (int) y), 300, 200);
        if (!validateAndShow(room)) return;
        mainController.commitRoom(room);

        RoomNode rn = new RoomNode(room, mainController);
        makeSelectable(rn);
        canvas.getChildren().add(rn);
        canvas.registerNode(rn, room);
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

    /* -------------------------------------------------------------- */
    // Selektions-Hilfen -----------------------------------------------------

    private void makeSelectable(Node node) {
        node.setOnMouseClicked(e -> {
            if (currentTool != ToolType.SELECT) return;
            if (e.getTarget() instanceof Button) return;   // Button-Klick: nichts
            e.consume();

            Node eff = node;
            while (eff != null && eff != canvas &&
                   !(eff instanceof RoomNode) && !(eff instanceof WallNode) &&
                   !(eff instanceof FurnitureNode)) {
                eff = eff.getParent();
            }
            if (selectedNode != null && selectedNode != eff) clearSelection();
            selectedNode = eff;

            if (eff instanceof RoomNode rn)        rn.setHandlesVisible(true);
            else if (eff instanceof WallNode wn)   wn.setHandlesVisible(true);
            else if (eff instanceof FurnitureNode fn) fn.showRotateButton(true);
        });
    }

    private void selectNode(Node node) {
        clearSelection();
        selectedNode = node;
        if (node instanceof RoomNode rn)          rn.setHandlesVisible(true);
        else if (node instanceof WallNode wn)     wn.setHandlesVisible(true);
        else if (node instanceof FurnitureNode fn) fn.showRotateButton(true);
    }

    private void clearSelection() {
        if (selectedNode instanceof RoomNode rn)          rn.setHandlesVisible(false);
        else if (selectedNode instanceof WallNode wn)    wn.setHandlesVisible(false);
        else if (selectedNode instanceof FurnitureNode fn) fn.showRotateButton(false);
        selectedNode = null;
    }

    /* -------------------------------------------------------------- */
    // Lösch-Logik mit Validierung -----------------------------------------

    private void deleteNodeWithValidation(Node node) {
        Object model = canvas.getModelMap().get(node);
        Project project = mainController.getCurrentProject();

        /* ---------- Möbel ---------- */
        if (model instanceof FurnitureObject fo) {
            mainController.removePlanObjekte(fo);
            canvas.deleteNode(node);
            return;
        }

        if (model instanceof WallObject wo) {
            mainController.removePlanObjekte(wo);  // Wird genauso behandelt wie Möbel
            canvas.deleteNode(node);
            return;
        }


        /* ---------- Räume ---------- */
        if (model instanceof Room room) {
            project.removeRoom(room);                       // tentative remove
            List<RuleViolation> v = mainController.getProjectService().validate();
            if (!v.isEmpty()) {
                project.addRoom(room);                      // rollback
                showViolations(v);
                return;
            }
            mainController.removeRoom(room);               // RemoveRoomCommand
            canvas.deleteNode(node);
            return;
        }

        /* ---------- Wände ---------- */
        if (model instanceof Wall wall) {
            project.removeWall(wall);
            List<RuleViolation> v = mainController.getProjectService().validate();
            if (!v.isEmpty()) {
                project.addWall(wall);
                showViolations(v);
                return;
            }
            mainController.removeWall(wall);               // RemoveWallCommand
            canvas.deleteNode(node);
        }
    }

    /* -------------------------------------------------------------- */
    // Validierungshilfe ----------------------------------------------------

    private boolean validateAndShow(Object model) {
        List<RuleViolation> v = (model instanceof Room r)
                              ? mainController.validateRoom(r)
                              : (model instanceof Wall w)
                                ? mainController.validateWall(w)
                              : (model instanceof PlanObject o)
                                ? mainController.validateFurniture(o)
                                : List.of();
        if (!v.isEmpty()) {
            mainController.showViolations(v);
            return false;
        }
        return true;
    }

    /* -------------------------------------------------------------- */
    // Utility-Methoden -----------------------------------------------------

    private boolean isInsideRoomNode(Node node) {
        while (node != null && node != canvas) {
            if (node instanceof RoomNode) return true;
            node = node.getParent();
        }
        return false;
    }

    private void showViolations(List<RuleViolation> violations) {
        String msg = violations.stream().map(RuleViolation::getMessage)
                               .collect(Collectors.joining("\n"));
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Regelverletzung");
        alert.setHeaderText("Folgende Probleme wurden erkannt:");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    /* -------------------------------------------------------------- */
    // Initiales Drag-&-Drop-Setup -----------------------------------------

    private void initDragAndDrop() {
        canvas.setOnDragOver(ev -> {
            if (ev.getDragboard().hasString()) ev.acceptTransferModes(TransferMode.COPY);
            ev.consume();
        });

        canvas.setOnDragDropped((DragEvent ev) -> {
            Dragboard db = ev.getDragboard();
            if (!db.hasString()) { ev.setDropCompleted(false); return; }

            String iconPath = db.getString();

            FurnitureCatalog.fromIcon(iconPath).ifPresentOrElse(meta -> {
                Coordinate pos = new Coordinate((int) ev.getX(), (int) ev.getY());
                FurnitureObject fo = new FurnitureObject(
                        meta.planPath(), meta.widthPx(), meta.heightPx(),
                        meta.stackable(), pos);

                Room containingRoom = findRoomFor(fo.getPosition());
                fo.setRoomId(containingRoom != null ? containingRoom.getId() : null);

                mainController.commitFurniture(fo);
                if (!validateAndShow(fo)) {
                    mainController.removePlanObjekte(fo); 
                    return;
                }

                mainController.getProjectService()
                              .getCurrentProject()
                              .getPlanObjects()
                              .add(fo);

                FurnitureNode node = new FurnitureNode(fo, mainController); // FIX: ohne scale
                makeSelectable(node);
                canvas.getChildren().add(node);
                canvas.registerNode(node, fo);
                ev.setDropCompleted(true);

            }, () -> {
                System.err.println("⚠️ Kein Catalog-Eintrag für " + iconPath);
                ev.setDropCompleted(false);
            });
            ev.consume();
        });
    }

    /* -------------------------------------------------------------- */
    // Hilfs-Utilities ------------------------------------------------------

    private boolean isEventOnButton(MouseEvent e) {
        Node t = (Node) e.getTarget();
        while (t != null) {
            if (t instanceof Button) return true;
            t = t.getParent();
        }
        return false;
    }

    public void setCanvasPane(CanvasPane canvas) { this.canvas = canvas; }

    /** Lädt alle Modell-Elemente des Projekts neu in die Canvas. */
    public void setProject(Project currentProject) {
        canvas.getChildren().clear();
        canvas.clearModelMap();

        for (Room r : currentProject.getRooms()) {
            RoomNode rn = new RoomNode(r, mainController);
            makeSelectable(rn);
            canvas.getChildren().add(rn);
            canvas.registerNode(rn, r);
        }

        for (Wall w : currentProject.getWalls()) {
            if (currentProject.getRooms().stream().anyMatch(r -> r.getWalls().contains(w))) continue;
            WallNode wn = new WallNode(w, mainController);
            wn.enableLineDrag();
            makeSelectable(wn);
            canvas.getChildren().add(wn);
            canvas.registerNode(wn, w);
        }

        for (Floor f : currentProject.getFloors()) {
            // TODO: Floors darstellen?
        }

        for (PlanObject obj : currentProject.getPlanObjects()) {
            if (obj instanceof FurnitureObject furniture) {
                FurnitureNode fn = new FurnitureNode(furniture, mainController);
                makeSelectable(fn);
                canvas.getChildren().add(fn);
                canvas.registerNode(fn, furniture);
            }
        }
    }

    public Room findRoomFor(Coordinate pos) {
        double x = pos.getX();
        double y = pos.getY();

        for (Room room : mainController.getProjectService().getCurrentProject().getRooms()) {
            if (x >= room.getLeft() && x <= room.getRight()
            && y >= room.getTop()  && y <= room.getBottom()) {
                return room;
            }
        }
        return null; // если ни одна комната не подходит
    }


    public void placeWallObject(WallObject.Type type) {
        pendingWallObjectType = type;
        setTool(ToolType.NONE); // damit kein Konflikt mit z.B. SELECT
        canvas.setCursor(Cursor.CROSSHAIR); // Zeigt: Benutzer soll jetzt klicken
    }


    private double computeOffsetAlongWall(Wall wall, double x, double y) {
        double x1 = wall.getStartX();
        double y1 = wall.getStartY();
        double x2 = wall.getEndX();
        double y2 = wall.getEndY();

        double dx = x2 - x1;
        double dy = y2 - y1;

        double px = x - x1;
        double py = y - y1;

        double wallLength = Math.hypot(dx, dy);
        if (wallLength == 0) return 0;

        return (px * dx + py * dy) / wallLength;
    }

    private WallNode findWallNode(Node node) {
        while (node != null && node != canvas) {
            if (node instanceof WallNode wn) return wn;
            node = node.getParent();
        }
        return null;
    }

    private void showComingSoon() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("In Arbeit");
        alert.setHeaderText(null);
        alert.setContentText("🔌 Steckdosen können bald platziert werden.");
        alert.showAndWait();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }


}
