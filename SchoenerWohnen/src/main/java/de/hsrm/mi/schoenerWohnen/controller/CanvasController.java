package de.hsrm.mi.schoenerWohnen.controller;

import java.util.ArrayList;
import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.WallObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveFloorCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveRoomCascadeCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.FurnitureCatalog;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;
import de.hsrm.mi.schoenerWohnen.gui.comp.FloorNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.FurnitureNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.RoomNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallObjectNode;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.VBox;

/**
 * Controller-Klasse zur Verwaltung der Zeichenfläche (Canvas) für die Planung von Räumen, Etagen, Wänden und Objekten.
 * Steuert die Benutzerinteraktion, Werkzeugauswahl und Datenbindung zum Modell.
 */
public class CanvasController {

    /** Werkzeugtypen für die Benutzerinteraktion. */
    public enum ToolType {
        NONE, SELECT, DELETE, ROOM, FLOOR, HAND, DOOR, WINDOW
    }

    private CanvasPane canvas;

    private final MainController mainController;
    private ToolType currentTool = ToolType.NONE;
    private Node selectedNode;
    int currentFloorIndex;

    /**
     * Konstruktor: Initialisiert den Controller mit einer Canvas und MainController.
     * @param canvas Zeichenfläche
     * @param mainController Hauptcontroller
     */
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
            if (isEventOnButton(e))
                return; // Button-Klicks ignorieren
            onCanvasMouseClicked(e);
        });

        if (mainController.getToolBarController() != null) {
            mainController.getToolBarController().updateFloorNavigationButtons();
        }
    }

    /**
     * Gibt die aktuelle Zeichenfläche zurück.
     * @return CanvasPane-Instanz
     */
    public CanvasPane getCanvas() {
        return canvas;
    }


    /**
     * Setzt das aktuelle Werkzeug und aktualisiert den Cursor.
     * @param tool Werkzeugtyp
     */
    public void setTool(ToolType tool) {
        this.currentTool = tool;
        canvas.setCursor(tool == ToolType.HAND ? Cursor.HAND : Cursor.DEFAULT);
        clearSelection();
    }


    /**
     * Behandelt Mausklick auf dem Canvas (Platzierung, Selektion, etc.).
     * @param e MouseEvent
     */
    private void onCanvasMouseClicked(MouseEvent e) {
        if (isEventOnButton(e))
            return;

        Node tgt = (Node) e.getTarget();
        double x = e.getX(), y = e.getY();

        if (isWallObjectTool(currentTool)) {
            handleWallObjectClick(tgt, x, y);
        } else if (tgt == canvas || isInsideFloorNode(tgt)) { // ← вместо instanceof FloorNode
            handleCanvasClick(x, y, e);
        } else {
            handleNodeClick(tgt);
        }

        e.consume();
    }


    /**
     * Prüft, ob ein Werkzeug ein Wandobjekt-Werkzeug ist.
     * @param tool Werkzeugtyp
     * @return true, wenn Wandobjekt
     */
    private boolean isWallObjectTool(ToolType tool) {
        return tool == ToolType.DOOR || tool == ToolType.WINDOW;
    }


    /**
     * Behandelt Klick auf ein Canvas-Element basierend auf aktuellem Werkzeug.
     * @param x X-Position
     * @param y Y-Position
     * @param e MouseEvent
     */
    private void handleCanvasClick(double x, double y, MouseEvent e) {
        Node tgt = (Node) e.getTarget();
        switch (currentTool) {
            case SELECT -> clearSelection();
            case DELETE -> deleteNodeWithValidation(tgt);
            case ROOM -> addRoom((int) x, (int) y);
            case FLOOR -> addFloor(x, y);
            default -> {
            }
        }
    }


    /**
     * Behandelt Klicks bezogen auf Wände und Wandobjekte.
     * @param tgt Zielnode
     * @param x X-Position
     * @param y Y-Position
     */
    private void handleWallObjectClick(Node tgt, double x, double y) {
        WallNode wallNode = findWallNode(tgt);
        if (wallNode == null) {
            canvas.showError("Bitte auf eine Wand klicken...");
            return;
        }
        Wall wall = wallNode.getWall();

        WallObject.Type type = switch (currentTool) {
            case DOOR   -> WallObject.Type.DOOR;
            case WINDOW -> WallObject.Type.WINDOW;
            default     -> null;
        };
        if (type == null) return;

        double breite = 60;

        double offset = computeOffsetAlongWall(wall, x, y);

        WallObject obj = new WallObject("Wandobjekt", (int)breite, new Coordinate(0,0), type);
        obj.setWallId(wall.getId());
        obj.setWall(wall);
        obj.setOffset(offset);

        Room host = findRoomContainingWall(wall);
        if (host != null) host.addWallObject(obj);

        WallObjectNode node = new WallObjectNode(obj, mainController);
        makeSelectable(node);
        canvas.getChildren().add(node);
        canvas.registerNode(node, obj);
    }


    /**
     * Sucht den Raum, der eine bestimmte Wand enthält.
     * @param wall Wandobjekt
     * @return Raum oder null
     */
    public Room findRoomContainingWall(Wall wall) {
        for (Room r : mainController.getCurrentProject().getRooms()) {
            if (r.getWalls().contains(wall)) return r;
        }
        return null;
    }





    /**
     * Behandelt Klicks auf beliebige Node-Elemente (z. B. zur Selektion oder Löschung).
     * @param node Zielnode
     */
    private void handleNodeClick(Node node) {
        Node original = node;
        Node p = node;

        if (!(node instanceof RoomNode) &&
                !(node instanceof WallNode) &&
                !(node instanceof FurnitureNode) &&
                !(node instanceof WallObjectNode) &&
                !(node instanceof FloorNode)) // ① FloorNode ergänzen
        {
            /* ---------- Floor suchen ---------------------------------- */
            p = original;
            while (p != null && p != canvas && !(p instanceof FloorNode))
                p = p.getParent();
            if (p instanceof FloorNode)
                node = p; // → Floor gefunden
            else {
                /* ---------- Room suchen -------------------------------- */
                p = original;
                while (p != null && p != canvas && !(p instanceof RoomNode))
                    p = p.getParent();
                if (p instanceof RoomNode)
                    node = p;
                else {
                    /* ---------- Wall suchen --------------------------- */
                    p = original;
                    while (p != null && p != canvas && !(p instanceof WallNode))
                        p = p.getParent();
                    if (p instanceof WallNode)
                        node = p;
                    else {
                        /* ---------- Furniture suchen ----------------- */
                        p = original;
                        while (p != null && p != canvas &&
                                !(p instanceof FurnitureNode))
                            p = p.getParent();
                        if (p instanceof FurnitureNode)
                            node = p;
                        else {
                            /* ---------- WallObject suchen ------------ */
                            p = original;
                            while (p != null && p != canvas &&
                                    !(p instanceof WallObjectNode))
                                p = p.getParent();
                            if (p instanceof WallObjectNode)
                                node = p;
                            else
                                node = original; // fallback
                        }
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





    /* -------------------------------------------------------------- */
    // Erstellung neuer Elemente -------------------------------------------


    /**
     * Fügt einen neuen Raum an der gegebenen Position hinzu.
     * @param x X-Position
     * @param y Y-Position
     */
    private void addRoom(double x, double y) {

        Floor target = getCurrentFloor();
        if (target == null) {
            target = getCurrentFloor();
        }

        Room room = new Room(new Coordinate((int) x, (int) y), 300, 200);

        List<RuleViolation> v = mainController.validateRoom(room, target);
        if (!v.isEmpty()) { 
            mainController.showViolations(v);
            return;
        }

        mainController.commitRoom(room, target);

        RoomNode rn = new RoomNode(room, mainController);
        makeSelectable(rn);
        canvas.getChildren().add(rn);
        canvas.registerNode(rn, room);
    }






    /**
     * Fügt eine neue Etage hinzu, inklusive optionaler Übernahme existierender Räume.
     * @param clickX X-Position
     * @param clickY Y-Position
     */
        private void addFloor(double clickX, double clickY) {
        DoubleProperty width = new SimpleDoubleProperty();
        DoubleProperty height = new SimpleDoubleProperty();

        if (!canvas.showFloorSizeDialog(width, height)) {
            return;
        }

        int index = mainController.getCurrentProject().getFloors().size();
        Floor floor = new Floor("Etage " + (index + 1));
        floor.setLevel(index + 1);
        floor.setPosition(clickX, clickY);
        floor.setSize(width.get(), height.get());

        mainController.commitFloor(floor);

        if (mainController.getCurrentProject().getFloors().size() < 2) {
            List<Room> candidates = new ArrayList<>(mainController.getCurrentProject().getRooms());

            for (Room r : candidates) {
                if (isInside(floor, r)) {
                    mainController.getCurrentProject().removeRoom(r);
                    floor.addRoom(r);

                    Node roomNode = canvas.getNodeFor(r);
                    if (roomNode != null) {
                        canvas.deleteNode(roomNode);
                    }

                    RoomNode rn = new RoomNode(r, mainController);
                    makeSelectable(rn);
                    canvas.getChildren().add(rn);
                    canvas.registerNode(rn, r);

                    for (WallNode wn : rn.getWallNodes()) {
                        canvas.registerNode(wn, wn.getWall());
                    }

                    for (FurnitureObject fo : r.getFurnitureObjects()) {
                        FurnitureNode fn = new FurnitureNode(fo, mainController);
                        makeSelectable(fn);
                        canvas.getChildren().add(fn);
                        canvas.registerNode(fn, fo);
                    }
                }
            }
        }

        currentFloorIndex = index;
        showFloor(index);

        if (mainController.getToolBarController() != null) {
            mainController.getToolBarController().updateFloorNavigationButtons();
        }
    }



    /* -------------------------------------------------------------- */
    // Selektions-Hilfen-Floor -----------------------------------------------------


    /**
     * Ruft den aktuellen Etagenindex ab.
     * @return Index der aktuellen Etage
     */
    public int getCurrentFloorIndex() {
        return currentFloorIndex;
    }


    /**
     * Ermittelt die aktuell angezeigte Etage.
     * @return Floor-Instanz oder null
     */
    public Floor getCurrentFloor() {
        List<Floor> floors = mainController.getCurrentProject().getFloors();
        if (currentFloorIndex >= 0 && currentFloorIndex < floors.size()) {
            return floors.get(currentFloorIndex);
        }
        return null;
    }


     /**
     * Zeigt eine Etage anhand ihres Index im Canvas an.
     * @param index Etagenindex
     */
    public void showFloor(int index) {
        Project project = mainController.getCurrentProject();
        List<Floor> floors = project.getFloors();
        if (index < 0 || index >= floors.size())
            return;

        currentFloorIndex = index;
        Floor floor = floors.get(index);
        System.out.println("Etage " + floor.getName() + " has " + floor.getRooms().size() + " rooms.");

        canvas.getChildren().clear();
        canvas.clearModelMap();
        canvas.setFloorName(floor.getName());

        FloorNode floorNode = new FloorNode(floor, mainController);
        floorNode.setLayoutX(floor.getX());
        floorNode.setLayoutY(floor.getY());
        canvas.getChildren().add(floorNode);
        canvas.registerNode(floorNode, floor);

        for (Room room : floor.getRooms()) {
            RoomNode rn = new RoomNode(room, mainController);
            makeSelectable(rn);
            canvas.getChildren().add(rn);
            canvas.registerNode(rn, room);
            for (WallNode wn : rn.getWallNodes()) {
                canvas.registerNode(wn, wn.getWall());
            }
            for (FurnitureObject fo : room.getFurnitureObjects()) {
                FurnitureNode node = new FurnitureNode(fo, mainController);
                makeSelectable(node);
                canvas.getChildren().add(node);
                canvas.registerNode(node, fo);
            }
        }

        for (Wall wall : floor.getWalls()) {
            if (floor.getRooms().stream().noneMatch(r -> r.getWalls().contains(wall))) {
                WallNode wn = new WallNode(wall, mainController);
                wn.enableLineDrag();
                makeSelectable(wn);
                canvas.getChildren().add(wn);
                canvas.registerNode(wn, wall);
            }
        }

        if (mainController.getToolBarController() != null) {
            mainController.getToolBarController().updateFloorNavigationButtons();
        }
    }





    /**
     * Initialisiert Drag-&-Drop-Mechanismus für Möbel.
     */
    private void initDragAndDrop() {
        canvas.setOnDragOver(ev -> {
            if (ev.getDragboard().hasString())
                ev.acceptTransferModes(TransferMode.COPY);
            ev.consume();
        });

        canvas.setOnDragDropped((DragEvent ev) -> {
            Dragboard db = ev.getDragboard();
            if (!db.hasString()) {
                ev.setDropCompleted(false);
                return;
            }

            String iconPath = db.getString();

            FurnitureCatalog.fromIcon(iconPath).ifPresentOrElse(meta -> {
                Coordinate pos = new Coordinate((int) ev.getX(), (int) ev.getY());
                FurnitureObject fo = new FurnitureObject(
                        meta.planPath(), meta.widthPx(), meta.heightPx(),
                        meta.stackable(), pos);

                Room containingRoom = findRoomFor(fo.getPosition());

                if (containingRoom != null) {
                    mainController.commitFurniture(fo, containingRoom);

                    if (!validateAndShow(fo)) {
                        mainController.removePlanObjekte(fo);
                        return;
                    }

                } else {
                    validateAndShow(fo);
                    return; 
                }


                FurnitureNode node = new FurnitureNode(fo, mainController);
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









    /* ---------------------------------------------------------------------------------------------------------------------------- */
    // -------------------------------------------------------------- Selektions-Hilfen -----------------------------------------------------


    /**
    * Markiert ein Node-Element auswählbar und registriert Klickverhalten.
    * @param node Die auswählbare Node
    */
    private void makeSelectable(Node node) {
        node.setOnMouseClicked(e -> {
            if (currentTool != ToolType.SELECT)
                return;
            if (e.getTarget() instanceof Button)
                return; // Button-Klick: nichts
            e.consume();

            Node eff = node;
            while (eff != null && eff != canvas &&
                    !(eff instanceof RoomNode) && !(eff instanceof WallNode) &&
                    !(eff instanceof FurnitureNode)) {
                eff = eff.getParent();
            }
            if (selectedNode != null && selectedNode != eff)
                clearSelection();
            selectedNode = eff;

            if (eff instanceof RoomNode rn)
                rn.setHandlesVisible(true);
            else if (eff instanceof WallNode wn)
                wn.setHandlesVisible(true);
            else if (eff instanceof FurnitureNode fn)
                fn.showRotateButton(true);
        });
    }


    /**
     * Selektiert das übergebene Node-Element.
     * @param node Die Node zur Selektion
     */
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


    /**
     * Hebt eine bestehende Selektion auf.
     */
    private void clearSelection() {
        if (selectedNode instanceof RoomNode rn)
            rn.setHandlesVisible(false);
        else if (selectedNode instanceof WallNode wn)
            wn.setHandlesVisible(false);
        else if (selectedNode instanceof FurnitureNode fn)
            fn.showRotateButton(false);
        selectedNode = null;
    }

    /* ---------------------------------------------------------------------------------------------------------------------------- */
    // --------------------------------------------------------------Lösch-Logik mit Validierung -----------------------------------------


    /**
     * Löscht ein Node-Element mit Validierungslogik.
     * @param node Zu löschende Node
     */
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
            mainController.removePlanObjekte(wo);
            canvas.deleteNode(node);
            return;
        }

        /* ---------- Räume ---------- */
        if (model instanceof Room room) {

            for (PlanObject po : room.getPlanObjects()) {
                Node n = canvas.getNodeFor(po);
                if (n != null)
                    canvas.deleteNode(n);
            }

            canvas.deleteNode(node);

            mainController.execute(
                    new RemoveRoomCascadeCommand(
                            mainController.getProjectService(), room));
            return;
        }

        /* ---------- Wände ---------- */
        if (model instanceof Wall wall) {
        }

        if (model instanceof Floor floor) {
            if (!canvas.confirmDeleteFloor()) return;

            mainController.execute(new RemoveFloorCommand(
                mainController.getProjectService(), floor
            ));

            Project prj = mainController.getCurrentProject();
            int newIndex = Math.max(0, currentFloorIndex - 1);
            
            if (prj.getFloors().isEmpty()) {
                canvas.getChildren().clear();
                canvas.clearModelMap();
                currentFloorIndex = -1;
            } else {
                showFloor(newIndex);
            }

            if (mainController.getToolBarController() != null)
                mainController.getToolBarController().updateFloorNavigationButtons();
        }



    }

    /**
     * Validiert ein Modellobjekt und zeigt ggf. Regelverletzungen an.
     * @param model Modellobjekt
     * @return true, wenn keine Regelverletzung vorliegt
     */
    private boolean validateAndShow(Object model) {
        List<RuleViolation> v = (model instanceof Room r)
                              ? mainController.validateRoom(r, null)
                              : (model instanceof Wall w)
                                ? null
                              : (model instanceof FurnitureObject fo)
                                ? mainController.validateFurniture(fo)
                              : (model instanceof WallObject wo)
                                ? null
                                : List.of();
        if (!v.isEmpty()) {
            mainController.showViolations(v);
            return false;
        }
        return true;
    }

    /* -------------------------------------------------------------- */
    // --------------------------------------------------------------Hilfs-Utilities-Methoden -----------------------------------------------------

    /**
     * Prüft, ob ein Node innerhalb eines RoomNode liegt.
     * @param node Zu prüfende Node
     * @return true, wenn innerhalb
     */
    private boolean isInsideRoomNode(Node node) {
        while (node != null && node != canvas) {
            if (node instanceof RoomNode)
                return true;
            node = node.getParent();
        }
        return false;
    }


    /**
     * Prüft, ob ein Maus-Event auf einem Button stattfindet.
     * @param e MouseEvent
     * @return true, wenn auf einem Button
     */
    private boolean isEventOnButton(MouseEvent e) {
        Node t = (Node) e.getTarget();
        while (t != null) {
            if (t instanceof Button)
                return true;
            t = t.getParent();
        }
        return false;
    }


    /**
     * Setzt ein neues Projekt auf dem Canvas und rendert dessen Inhalte.
     * @param project Projektinstanz
     */
    public void setProject(Project project) {

        canvas.getChildren().clear();
        canvas.clearModelMap();

        /*  Etagen + deren Kinder */
        for (Floor fl : project.getFloors()) {

            FloorNode fn = new FloorNode(fl, mainController);
            fn.setLayoutX(fl.getX());
            fn.setLayoutY(fl.getY());

            canvas.getChildren().add(fn);
            canvas.registerNode(fn, fl);
            makeSelectable(fn);

            // ─ Rooms im Floor
            for (Room r : fl.getRooms()) {
                RoomNode rn = new RoomNode(r, mainController);
                canvas.getChildren().add(rn);
                canvas.registerNode(rn, r);
                makeSelectable(rn);

                // Walls aus dem Room
                for (WallNode wn : rn.getWallNodes()) {
                    canvas.registerNode(wn, wn.getWall());
                }

                // Furniture im Room
                for (FurnitureObject fo : r.getFurnitureObjects()) {
                    FurnitureNode fnode = new FurnitureNode(fo, mainController);
                    canvas.getChildren().add(fnode);
                    canvas.registerNode(fnode, fo);
                    makeSelectable(fnode);
                }
            }
        }

        /* 2) Rooms/Walls/Möbel OHNE Floor (Fallback) */
        for (Room r : project.getRooms()) {
            if (project.getFloors().stream().anyMatch(fl -> fl.getRooms().contains(r)))
                continue; // schon gezeichnet
            RoomNode rn = new RoomNode(r, mainController);
            canvas.getChildren().add(rn);
            canvas.registerNode(rn, r);
            makeSelectable(rn);
            for (FurnitureObject fo : r.getFurnitureObjects()) {
                FurnitureNode fnode = new FurnitureNode(fo, mainController);
                canvas.getChildren().add(fnode);
                canvas.registerNode(fnode, fo);
                makeSelectable(fnode);
            }
        }

        for (Wall w : project.getWalls()) {
            boolean insideAnyRoom = project.getRooms().stream()
                    .anyMatch(r -> r.getWalls().contains(w));
            if (insideAnyRoom)
                continue;

            WallNode wn = new WallNode(w, mainController);
            wn.enableLineDrag();
            canvas.getChildren().add(wn);
            canvas.registerNode(wn, w);
            makeSelectable(wn);
        }

        for (PlanObject po : project.getPlanObjects()) {
            if (!(po instanceof FurnitureObject fo))
                continue;

            boolean alreadyDrawn = project.getFloors().stream()
                    .flatMap(fl -> fl.getFurnitureObjects().stream())
                    .anyMatch(fo::equals);

            if (alreadyDrawn)
                continue;

            FurnitureNode fn = new FurnitureNode(fo, mainController);
            canvas.getChildren().add(fn);
            canvas.registerNode(fn, fo);
            makeSelectable(fn);
        }
    }


    /**
     * Sucht den Raum, der eine bestimmte Position enthält.
     * @param pos Koordinatenposition
     * @return Raum, wenn enthalten, sonst null
     */
    public Room findRoomFor(Coordinate pos) {
        double x = pos.getX();
        double y = pos.getY();

        Floor currentFloor = getCurrentFloor();
            if (currentFloor != null) {
                for (Room room : currentFloor.getRooms()) {
                    if (x >= room.getLeft() && x <= room.getRight()
                    && y >= room.getTop()  && y <= room.getBottom()) {
                        return room;
                    }
                }
            } else {
                for (Room room : mainController.getCurrentProject().getRooms()) {
                    if (x >= room.getLeft() && x <= room.getRight()
                    && y >= room.getTop()  && y <= room.getBottom()) {
                        return room;
                    }
                }
            }
        return null;
    }


    /**
     * Bereitet das Platzieren eines Wandobjekts vor.
     * @param type Typ des Wandobjekts
     */
    public void placeWallObject(WallObject.Type type) {
        setTool(ToolType.NONE);
        canvas.setCursor(Cursor.CROSSHAIR);
    }


    /**
     * Berechnet den Offset eines Punkts entlang einer Wand.
     * @param wall Wandobjekt
     * @param x X-Position
     * @param y Y-Position
     * @return Offset entlang der Wand
     */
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
        if (wallLength == 0)
            return 0;

        return (px * dx + py * dy) / wallLength;
    }


    /**
     * Findet das nächstgelegene WallNode für eine gegebene Node.
     * @param node Ausgangsnode
     * @return WallNode oder null
     */
    private WallNode findWallNode(Node node) {
        while (node != null && node != canvas) {
            if (node instanceof WallNode wn)
                return wn;
            node = node.getParent();
        }
        return null;
    }


     /**
     * Prüft, ob eine Node innerhalb eines FloorNode liegt.
     * @param n Node
     * @return true, wenn innerhalb
     */
    private boolean isInsideFloorNode(Node n) {
        while (n != null && n != canvas) {
            if (n instanceof FloorNode)
                return true;
            n = n.getParent();
        }
        return false;
    }


    /**
     * Prüft, ob ein Raum komplett innerhalb eines Floors liegt.
     * @param floor Der Floor
     * @param room Der Raum
     * @return true, wenn enthalten
     */
    private boolean isInside(Floor floor, Room room) {
        return room.getLeft() >= floor.getLeft() &&
                room.getRight() <= floor.getRight() &&
                room.getTop() >= floor.getTop() &&
                room.getBottom() <= floor.getBottom();
    }

}