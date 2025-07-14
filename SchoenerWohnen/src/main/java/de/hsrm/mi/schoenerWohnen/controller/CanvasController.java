package de.hsrm.mi.schoenerWohnen.controller;

import java.util.ArrayList;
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
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveRoomCascadeCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.FurnitureCatalog;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;
import de.hsrm.mi.schoenerWohnen.gui.comp.FloorNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.FurnitureNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.RoomNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallObjectNode;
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

public class CanvasController {

    public enum ToolType {
        NONE, SELECT, DELETE, WALL, ROOM, FLOOR, HAND, DOOR, WINDOW, SOCKET
    }

    private CanvasPane canvas;

    private final MainController mainController;
    private ToolType currentTool = ToolType.NONE;
    private Node selectedNode;
    private WallObject.Type pendingWallObjectType = null;
    int currentFloorIndex;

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
            if (isEventOnButton(e))
                return; // Button-Klicks ignorieren
            onCanvasMouseClicked(e);
        });

        if (mainController.getToolBarController() != null) {
            mainController.getToolBarController().updateFloorNavigationButtons();
        }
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

    private boolean isWallObjectTool(ToolType tool) {
        return tool == ToolType.DOOR || tool == ToolType.WINDOW || tool == ToolType.SOCKET;
    }

    private void handleCanvasClick(double x, double y, MouseEvent e) {
        Node tgt = (Node) e.getTarget();
        switch (currentTool) {
            case SELECT -> clearSelection();
            case DELETE -> deleteNodeWithValidation(tgt);
            case WALL -> addWall(x, y);
            case ROOM -> addRoom((int) x, (int) y);
            case FLOOR -> addFloor(x, y);
            default -> {
            }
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

        if (type == null)
            return;

        double offset = computeOffsetAlongWall(wall, x, y);
        WallObject obj = new WallObject("Wandobjekt", 60, new Coordinate((int) x, (int) y), type);
        obj.setWallId(wall.getId());
        obj.setWall(wall); // <<< DAS FEHLTE
        obj.setOffset(offset);

        // mainController.commitFurniture(obj);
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

        Project project = mainController.getCurrentProject();

        /*
         * 1) – zuerst die *aktuelle* Etage prüfen
         * (damit wir beim Arbeiten in Etage 2 nicht versehentlich
         * doch wieder Etage 1 erwischen).
         */
        Floor target = getCurrentFloor();
        // if (target == null || // noch keine Etage aktiv
        // !(x >= target.getLeft() && x <= target.getRight() &&
        // y >= target.getTop() && y <= target.getBottom())) {

        // /* 2) – ansonsten die „erste passende“ Etage suchen */
        // target = project.getFloors().stream()
        // .filter(f -> x >= f.getLeft() && x <= f.getRight()
        // && y >= f.getTop() && y <= f.getBottom())
        // .findFirst()
        // .orElse(null);
        // }
        if (target == null) {
            target = getCurrentFloor();
        }

        /* --- Raum anlegen ----------------------------------------- */
        Room room = new Room(new Coordinate((int) x, (int) y), 300, 200);

        /* 3) – Validierung stets *gegen* die gefundenen Daten */
        List<RuleViolation> v = mainController.validateRoom(room, target);
        if (!v.isEmpty()) { // Fehler → Dialog + Abbruch
            mainController.showViolations(v);
            return;
        }

        /* 4) – endgültig ins Modell aufnehmen */
        mainController.commitRoom(room, target);

        /* 5) – und in der Canvas darstellen */
        RoomNode rn = new RoomNode(room, mainController);
        makeSelectable(rn);
        canvas.getChildren().add(rn);
        canvas.registerNode(rn, room);
    }

    /** Fügt immer eine neue Etage hinzu und zeigt sie sofort an. */
    private void addFloor(double clickX, double clickY) {
        // ── 1) Dialog mit zwei Eingabefeldern ───────────────────────────
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Neue Etage");
        dlg.setHeaderText("Breite und Höhe der Etage angeben");

        TextField tfWidth = new TextField("800");
        TextField tfHeight = new TextField("600");

        VBox box = new VBox(10,
                new Label("Breite (px):"), tfWidth,
                new Label("Höhe (px):"), tfHeight);
        box.setPadding(new Insets(20));
        dlg.getDialogPane().setContent(box);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (dlg.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
            return;

        double width, height;
        try {
            width = Double.parseDouble(tfWidth.getText());
            height = Double.parseDouble(tfHeight.getText());
            if (width <= 0 || height <= 0)
                throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Bitte gültige Zahlen > 0 eingeben.");
            return;
        }

        // ── 2) Neues Floor-Objekt anlegen ───────────────────────────────
        int index = mainController.getCurrentProject().getFloors().size(); // 0-basiert
        Floor floor = new Floor("Etage " + (index + 1));

        floor.setLevel(index + 1);
        floor.setPosition(clickX, clickY);
        floor.setSize(width, height);

        mainController.commitFloor(floor);

        if (mainController.getProjectService().getCurrentProject().getFloors().size() < 2) {
            List<Room> candidates = new ArrayList<>(mainController.getCurrentProject().getRooms());

            for (Room r : candidates) {
                if (isInside(floor, r)) {
                    // 1. Modell: Aus root entfernen, in Floor verschieben
                    mainController.getCurrentProject().removeRoom(r);
                    floor.addRoom(r);

                    // 2. Canvas: Node suchen und ggf. neu zeichnen
                    Node roomNode = canvas.getNodeFor(r);
                    if (roomNode != null) {
                        canvas.deleteNode(roomNode);
                    }

                    RoomNode rn = new RoomNode(r, mainController);
                    makeSelectable(rn);
                    canvas.getChildren().add(rn);
                    canvas.registerNode(rn, r);

                    // Walls ebenfalls registrieren
                    for (WallNode wn : rn.getWallNodes()) {
                        canvas.registerNode(wn, wn.getWall());
                    }

                    // Möbel ebenfalls zeichnen
                    for (FurnitureObject fo : r.getFurnitureObjects()) {
                        FurnitureNode fn = new FurnitureNode(fo, mainController);
                        makeSelectable(fn);
                        canvas.getChildren().add(fn);
                        canvas.registerNode(fn, fo);
                    }
                }
            }
        }

        currentFloorIndex = index; // merken

        // ── 3) Direkt anzeigen ─────────────────────────────────────────
        showFloor(index); // nutzt deine showFloor-Logik

        // Toolbar aktualisieren
        if (mainController.getToolBarController() != null) {
            mainController.getToolBarController().updateFloorNavigationButtons();
        }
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
        List<Floor> floors = project.getFloors();
        if (index < 0 || index >= floors.size())
            return;

        currentFloorIndex = index;
        Floor floor = floors.get(index);
        System.out.println("Etage " + floor.getName() + " has " + floor.getRooms().size() + " rooms.");

        canvas.getChildren().clear();
        canvas.clearModelMap();
        canvas.setFloorName(floor.getName());

        // Etagenfläche selbst anzeigen
        FloorNode floorNode = new FloorNode(floor, mainController);
        floorNode.setLayoutX(floor.getX());
        floorNode.setLayoutY(floor.getY());
        canvas.getChildren().add(floorNode);
        canvas.registerNode(floorNode, floor);

        // Räume anzeigen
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

        // Freistehende Wände (wenn erlaubt)
        for (Wall wall : floor.getWalls()) {
            if (floor.getRooms().stream().noneMatch(r -> r.getWalls().contains(wall))) {
                WallNode wn = new WallNode(wall, mainController);
                wn.enableLineDrag();
                makeSelectable(wn);
                canvas.getChildren().add(wn);
                canvas.registerNode(wn, wall);
            }
        }

        // Möbel anzeigen

        // Wandobjekte anzeigen
        /*
         * for (WallObject obj : floor.getWallObjects()) {
         * WallObjectNode node = new WallObjectNode(obj, mainController);
         * makeSelectable(node);
         * canvas.getChildren().add(node);
         * canvas.registerNode(node, obj);
         * }
         */

        if (mainController.getToolBarController() != null) {
            mainController.getToolBarController().updateFloorNavigationButtons();
        }
    }

    /* -------------------------------------------------------------- */
    // Selektions-Hilfen -----------------------------------------------------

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
            mainController.removePlanObjekte(wo); // Wird genauso behandelt wie Möbel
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

            canvas.deleteNode(node); // RoomNode weg

            /* Statt vieler Einzel-Commands ⇒ EIN Composite-Command */
            mainController.execute(
                    new RemoveRoomCascadeCommand(
                            mainController.getProjectService(), room));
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
            mainController.removeWall(wall); // RemoveWallCommand
            canvas.deleteNode(node);
        }

        if (model instanceof Floor) {
            Floor floor = getCurrentFloor();
            if (floor == null)
                return;

            Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                    "Все комнаты, стены и мебель этого этажа будут безвозвратно удалены!",
                    ButtonType.OK, ButtonType.CANCEL);
            a.setTitle("Этаж удалить?");
            if (a.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK)
                return;

            mainController.removeFloor(floor);

            Project prj = mainController.getCurrentProject();

            // Удаляем связанные объекты
            for (Room r : new ArrayList<>(floor.getRooms())) {
                mainController.removeRoom(r);
                prj.removeRoom(r);
            }
            for (Wall w : new ArrayList<>(floor.getWalls())) {
                mainController.removeWall(w);
                prj.removeWall(w);
            }
            for (FurnitureObject fo : new ArrayList<>(floor.getFurnitureObjects())) {
                mainController.removePlanObjekte(fo);
            }

            // Сам этаж
            prj.removeFloor(floor);

            // Показать другой этаж или очистить холст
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

    /* -------------------------------------------------------------- */
    // Validierungshilfe ----------------------------------------------------

    private boolean validateAndShow(Object model) {
        List<RuleViolation> v = (model instanceof Room r)
                ? mainController.validateRoom(r, null)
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
            if (node instanceof RoomNode)
                return true;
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

                    if (!validateAndShow(fo)) { // (← schlägt praktisch nie fehl,
                        mainController.removePlanObjekte(fo); // weil host != null)
                        return;
                    }
                    // mainController.getProjectService().getCurrentProject().addPlanObject(fo,
                    // containingRoom);
                } else {
                    // direkte Regel-Prüfung → Hinweis liefern, Objekt verwerfen
                    validateAndShow(fo); // zeigt Dialog
                    return; // **kein** Einfügen in Projekt + Canvas
                }

                // mainController.getProjectService().getCurrentProject().addPlanObject(fo,
                // containingRoom);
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
            if (t instanceof Button)
                return true;
            t = t.getParent();
        }
        return false;
    }

    /** Lädt alle Modell-Elemente des Projekts neu in die Canvas. */
    public void setProject(Project project) {

        canvas.getChildren().clear();
        canvas.clearModelMap();

        /*
         * ───────────────────────────────────────────────────
         * 1) Etagen + deren Kinder
         * ───────────────────────────────────────────────────
         */
        for (Floor fl : project.getFloors()) {

            // ─ FloorNode
            FloorNode fn = new FloorNode(fl, mainController);
            fn.setLayoutX(fl.getX());
            fn.setLayoutY(fl.getY());

            canvas.getChildren().add(fn);
            canvas.registerNode(fn, fl);
            makeSelectable(fn); // falls Etage selektierbar sein soll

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

        /*
         * ───────────────────────────────────────────────────
         * 2) Rooms/Walls/Möbel OHNE Floor (Fallback)
         * ───────────────────────────────────────────────────
         */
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

    public Room findRoomFor(Coordinate pos) {
        double x = pos.getX();
        double y = pos.getY();

        ProjectService ps = mainController.getProjectService();
        Project project = ps.getCurrentProject();

        // 1. Suche in der aktuellen Etage (falls eine ausgewählt ist)
        Floor currentFloor = getCurrentFloor();
        if (currentFloor != null) {
            for (Room room : currentFloor.getRooms()) {
                if (x >= room.getLeft() && x <= room.getRight()
                        && y >= room.getTop() && y <= room.getBottom()) {
                    return room;
                }
            }
        }

        // 2. Fallback: Suche in den "root"-Räumen (ohne Etage)
        for (Room room : project.getRooms()) {
            if (x >= room.getLeft() && x <= room.getRight()
                    && y >= room.getTop() && y <= room.getBottom()) {
                return room;
            }
        }

        return null; // Kein Raum gefunden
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
        if (wallLength == 0)
            return 0;

        return (px * dx + py * dy) / wallLength;
    }

    private WallNode findWallNode(Node node) {
        while (node != null && node != canvas) {
            if (node instanceof WallNode wn)
                return wn;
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

    private boolean isInsideFloorNode(Node n) {
        while (n != null && n != canvas) {
            if (n instanceof FloorNode)
                return true;
            n = n.getParent();
        }
        return false;
    }

    private boolean isInside(Floor floor, Room room) {
        return room.getLeft() >= floor.getLeft() &&
                room.getRight() <= floor.getRight() &&
                room.getTop() >= floor.getTop() &&
                room.getBottom() <= floor.getBottom();
    }

}
