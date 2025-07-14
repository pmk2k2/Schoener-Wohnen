package de.hsrm.mi.schoenerWohnen.gui.comp;

import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.MoveFurnitureCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Nullable;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;


public class FurnitureNode extends Pane {

    /* ----------------------------------------------------------- */
    private final FurnitureObject model;
    private final ImageView       view;
    private double dragStartX, dragStartY;
    private int    oldModelX,  oldModelY;
    public final Button rotateButton = new javafx.scene.control.Button("↻");
    private boolean rotatePointerDown;      // ① Merker
    MainController mainController;


    /* ----------------------------------------------------------- */

    public FurnitureNode(FurnitureObject model,
                     MainController mainController) {
                        
        this.mainController = mainController;
        this.model = model;

        Image img = new Image(getClass().getResourceAsStream(model.getName()));
        view = new ImageView(img);

        double cmPerPixel = 1.0;                       
        double scale      = (model.getBreite() / cmPerPixel) / img.getWidth();

        view.setFitWidth(img.getWidth()  * scale);
        view.setFitHeight(img.getHeight() * scale);

        getChildren().add(view);

        // 🟢 Button-Stil und Position
        rotateButton.setText("↻");
        rotateButton.setStyle("-fx-background-color: white; -fx-border-color: gray; -fx-font-size: 14px;");
        rotateButton.setVisible(false); // erst sichtbar bei Bedarf
        rotateButton.setPickOnBounds(true); // wichtig
        rotateButton.setMouseTransparent(false); // sicherheitshalber

        rotateButton.addEventFilter(MouseEvent.MOUSE_PRESSED, ev -> {
            rotatePointerDown = true;        // ② Klick startet
        });
        rotateButton.addEventFilter(MouseEvent.MOUSE_RELEASED, ev -> {
            rotatePointerDown = false;       // ③ Klick beendet
        });

        rotateButton.setOnAction(ev -> {
            // 1) Zustand sichern
            float oldRot = model.getRotation();
            float   oldW   = model.getBreite();
            float   oldL   = model.getLaenge();
            Coordinate oldPos = model.getPosition();

            // 2) Neue Rotation berechnen
            float newRot = (oldRot + 90) % 360;
            model.setRotation(newRot);

            // 3) Breite / Länge tauschen, falls Wechsel von quer ↔ hoch
            boolean orientationChanged = (oldRot % 180) != (newRot % 180);
            if (orientationChanged) {
                model.setBreite(oldL);
                model.setLaenge(oldW);
            }

            // 4) Mittelpunkt halten ⇒ neue linke obere Ecke berechnen
            double cx = oldPos.getX() + oldW / 2.0;
            double cy = oldPos.getY() + oldL / 2.0;
            int newX = (int) Math.round(cx - model.getBreite() / 2.0);
            int newY = (int) Math.round(cy - model.getLaenge() / 2.0);
            model.setPosition(new Coordinate(newX, newY));

            // 5) Validierung
            List<RuleViolation> v = mainController.validateFurniture(model);
            if (!v.isEmpty()) {
                // ↩️  Rollback – alles zurücksetzen
                model.setRotation(oldRot);
                model.setBreite(oldW);
                model.setLaenge(oldL);
                model.setPosition(oldPos);
                refreshFromModel();
                mainController.showViolations(v);
                ev.consume();
                return;
            }

            // 6) Undo/Redo erfassen (falls du ein Rotate-Command hast, sonst Move + Resize)
            mainController.getProjectService().execute(
                new MoveFurnitureCommand(
                    mainController.getProjectService(),
                    model,
                    oldPos.getX(), oldPos.getY(),
                    newX, newY
                )
            );

            // 7) View und Pane-Größe an die neuen Maße anpassen
            refreshFromModel();
            showRotateButton(true); // Button sichtbar lassen
            ev.consume();
        });


        // 🟢 Lege FurnitureNode größer an als das Bild, damit Platz für Button ist
        double padding = 20; // extra Fläche für Button
        double paneWidth = view.getFitWidth() + padding;
        double paneHeight = view.getFitHeight() + padding;

        setPrefSize(paneWidth, paneHeight);
        setMinSize(paneWidth, paneHeight);
        setMaxSize(paneWidth, paneHeight);


        // 📌 Button rechts oben positionieren, sichtbar innerhalb des Panes
        rotateButton.setLayoutX(paneWidth - 25); // Abstand von rechts
        rotateButton.setLayoutY(5);              // Abstand von oben

        getChildren().add(rotateButton);
        rotateButton.toFront(); // falls andere Elemente ihn überdecken

        setPickOnBounds(true);
        setRotate(model.getRotation());

        relocate(model.getPosition().getX(), model.getPosition().getY());

        enableDrag();
            }

    public void showRotateButton(boolean show) {
        rotateButton.setVisible(show);
    }

    /* ------------------------------------------------------------------ */
    private void enableDrag() {
        
        
        addEventHandler(MouseEvent.MOUSE_PRESSED, ev -> {
            if (fromRotateButton(ev)) return;          // ← НЕ трогаем события кнопки
            if (!ev.isPrimaryButtonDown()) return;
        
            dragStartX = ev.getSceneX();
            dragStartY = ev.getSceneY();
            oldModelX  = model.getPosition().getX();
            oldModelY  = model.getPosition().getY();
            toFront();
            ev.consume();
        });
        
        addEventHandler(MouseEvent.MOUSE_DRAGGED, ev -> {
            if (fromRotateButton(ev)) return;
            double dx = ev.getSceneX() - dragStartX;
            double dy = ev.getSceneY() - dragStartY;
            setTranslateX(getTranslateX() + dx);
            setTranslateY(getTranslateY() + dy);
            dragStartX = ev.getSceneX();
            dragStartY = ev.getSceneY();
            ev.consume();
        });
        
        addEventHandler(MouseEvent.MOUSE_RELEASED, ev -> {
            if (fromRotateButton(ev)) return;

            int dx = (int) Math.round(getTranslateX());
            int dy = (int) Math.round(getTranslateY());
            if (dx == 0 && dy == 0) return;

            int newX = oldModelX + dx;
            int newY = oldModelY + dy;

            Coordinate oldPos = model.getPosition();
            model.setPosition(new Coordinate(newX, newY));

            Room oldRoom = findRoomFor(new Coordinate(oldModelX, oldModelY));
            Room newRoom = findRoomFor(model.getPosition());


            if (newRoom == null) {
                model.setPosition(oldPos);
                setTranslateX(0); setTranslateY(0);
                refreshFromModel();
                mainController.showViolations(
                    List.of(new RuleViolation("Möbel muss in einem Raum liegen", model))
                );
                return;
            }

            if (oldRoom != newRoom) {
                if (oldRoom != null) oldRoom.removePlanObject(model);
                if (newRoom != null) newRoom.addPlanObject(model);
                else                  model.setRoomId(null);
            }

            List<RuleViolation> v = isFurnitureValid();
            if (!v.isEmpty()) {
                /*  ▼▼  vollständiger Roll-back  ▼▼  */
                model.setPosition(oldPos);

                /* ---   Zuordnung zurückstellen   --- */          // NEW
                if (oldRoom != newRoom) {                          // NEW
                    if (newRoom != null) newRoom.removePlanObject(model);
                    if (oldRoom != null) oldRoom.addPlanObject(model);
                    else                 model.setRoomId(null);
                }                                                  // NEW

                setTranslateX(0); setTranslateY(0);
                refreshFromModel();
                mainController.showViolations(v);
                return;
            }

            // ✅ Änderungen übernehmen
            mainController.getProjectService().execute(new MoveFurnitureCommand(
                mainController.getProjectService(), model,
                oldPos.getX(), oldPos.getY(), newX, newY
            ));

            
            
            // 6) UI-Translation zurücksetzen und Ansicht aktualisieren
            setTranslateX(0);
            setTranslateY(0);
            refreshFromModel();

            if (model.isStackable()) {
                /*  →  Dies ist der Tisch:  nach vorn holen                     */
                this.toFront();
            } else {
                /*  →  Dies ist der Stuhl:  den (einen) Tisch vorn lassen,
                    damit der Stuhl darunter bleibt                         */
                getParent().lookupAll("*").stream()
                    .filter(n -> n instanceof FurnitureNode fn
                            && fn.getModel().isStackable())
                    .forEach(Node::toFront);
            }
            ev.consume();
        });
        
    }


    /* вспомогательная проверка */
    private boolean fromRotateButton(MouseEvent ev) {
        Node t = (Node) ev.getTarget();
        // сам rotateButton или любой его потомок
        while (t != null) {
            if (t instanceof ButtonBase) return true;
            t = t.getParent();
        }
        return false;
    }

    /* ------------------------------------------------------------------ */

    public void refreshFromModel() {
        relocate(model.getPosition().getX(), model.getPosition().getY());
        setRotate(model.getRotation());
    }

    public FurnitureObject getModel() { return model; }
    public boolean isRotatePointerDown() { return rotatePointerDown; }


    private List<RuleViolation> isFurnitureValid() {
        var violations = mainController.validateFurniture(model);
        return violations;
    }

    private @Nullable Room findRoomFor(Coordinate pos) {  // kopiert aus CanvasCtrl
        Project p = mainController.getProjectService().getCurrentProject();
        if (p == null) return null;

        double x = pos.getX(), y = pos.getY();
        for (Room r : p.getRooms()) {
            if (x >= r.getLeft() && x <= r.getRight()
            && y >= r.getTop()  && y <= r.getBottom()) {
                return r;
            }
        }
        return null;   // kein Raum gefunden
    }
}