/* ===== 2. View: RoomNode  ===================================== */
package de.hsrm.mi.schoenerWohnen.gui.comp;

import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import javafx.scene.Cursor;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class RoomNode extends Pane {

    private final Room room;          // ▶ gemeinsames Modell
    private final WallNode[] wn = new WallNode[4];     // N, E, S, W
    private final Circle[]   handle = new Circle[4];   // jeweils Mitte der Seite
    private double dragStartX, dragStartY;

    public RoomNode(Room room) {
        this.room = room;
        setPickOnBounds(false);

        /* 4 WallNodes aus den Modell-Wänden erstellen */
        List<Wall> w = room.getWalls();
        for (int i = 0; i < 4; i++) {
            wn[i] = new WallNode(w.get(i));   // <-- dieselben Objekte!
        }

        /* Resize-Griffe */
        for (int i = 0; i < 4; i++) {
            handle[i] = createHandle();
        }
        syncHandlePositions();
        setHandlesVisible(false);

        getChildren().addAll(wn);
        getChildren().addAll(handle);

        setupDrag();
        setupResize();
        setupDragForWalls(); 

    }

    /* ------------- Resize-Griffe ---------------------------------- */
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
        // index-Konvention: 0=N, 1=E, 2=S, 3=W
        handle[0].setCenterX(midX(wn[0]));
        handle[0].setCenterY(wn[0].getStartY());

        handle[2].setCenterX(midX(wn[2]));
        handle[2].setCenterY(wn[2].getStartY());

        handle[3].setCenterX(wn[3].getStartX());
        handle[3].setCenterY(midY(wn[3]));

        handle[1].setCenterX(wn[1].getStartX());
        handle[1].setCenterY(midY(wn[1]));
    }

    private double midX(WallNode w) { return (w.getStartX() + w.getEndX()) * .5; }
    private double midY(WallNode w) { return (w.getStartY() + w.getEndY()) * .5; }

    /* ------------- Resize-Logik ----------------------------------- */
    private void setupResize() {
        /* Oben (index 0) */
        handle[0].setOnMouseDragged(e -> {
            double y = e.getSceneY();
            room.resize(Double.NaN, y, null, null); // nur TOP ändern
            syncWallsAndHandles();
        });
        /* Unten (index 2) */
        handle[2].setOnMouseDragged(e -> {
            double y = e.getSceneY();
            room.resize(Double.NaN, null, null, y); // nur BOTTOM
            syncWallsAndHandles();
        });
        /* Links (index 3) */
        handle[3].setOnMouseDragged(e -> {
            double x = e.getSceneX();
            room.resize(x, null, null, null);       // nur LEFT
            syncWallsAndHandles();
        });
        /* Rechts (index 1) */
        handle[1].setOnMouseDragged(e -> {
            double x = e.getSceneX();
            room.resize(Double.NaN, null, x, null); // nur RIGHT
            syncWallsAndHandles();
        });
    }

    /* ------------- Drag-Logik ------------------------------------ */
    private void setupDrag() {
        this.setOnMousePressed(e -> {
            if (!(e.getTarget() instanceof Circle)) {
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
            }
        });
        this.setOnMouseDragged(e -> {
            if (!(e.getTarget() instanceof Circle)) {
                double dx = e.getSceneX() - dragStartX;
                double dy = e.getSceneY() - dragStartY;
                room.move(dx, dy);
                syncWallsAndHandles();
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
            }
        });
    }

    private void setupDragForWalls() {
        for (WallNode w : wn) {
            w.setOnMousePressed(e -> {
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
                e.consume();
            });
            w.setOnMouseDragged(e -> {
                double dx = e.getSceneX() - dragStartX;
                double dy = e.getSceneY() - dragStartY;
                room.move(dx, dy);
                syncWallsAndHandles();
                dragStartX = e.getSceneX();
                dragStartY = e.getSceneY();
                e.consume();
            });
        }
    }

    /* ------------- Hilfen ---------------------------------------- */
    private void syncWallsAndHandles() {
        for (WallNode w : wn) w.syncWithModel();
        syncHandlePositions();
    }

    public void refreshFromModel() {
        List<Wall> mw = room.getWalls();          // aktuelle Modell-Liste
        for (int i = 0; i < 4; i++) {
            if (wn[i].getWall() != mw.get(i)) {   // wurde in ProjectService ersetzt?
                wn[i].setWall(mw.get(i));         // ❸: UI-Linie an neue Wall binden
            }
        }
        syncWallsAndHandles();                    // Positionen aktualisieren
    }

    /* ------------- API ------------------------------------------- */
    public WallNode[] getWallNodes() { return wn; }
    public Room       getRoom()      { return room; }
}
