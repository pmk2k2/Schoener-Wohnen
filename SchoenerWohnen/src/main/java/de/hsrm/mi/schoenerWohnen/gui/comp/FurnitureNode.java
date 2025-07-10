package de.hsrm.mi.schoenerWohnen.gui.comp;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.MoveFurnitureCommand;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;

public class FurnitureNode extends Pane {

    /* ----------------------------------------------------------- */
    private final FurnitureObject model;
    private final MainController  mainController;
    private final ImageView       view;
    private double dragStartX, dragStartY;
    private int    oldModelX,  oldModelY;
    /* ----------------------------------------------------------- */

    public FurnitureNode(FurnitureObject model,
                         MainController mainController,
                         double scale /* z. B. 0.25 */) {
        this.model         = model;
        this.mainController = mainController;

        Image img = new Image(getClass().getResourceAsStream(model.getName()));
        view = new ImageView(img);
        view.setFitWidth (img.getWidth()  * scale);
        view.setFitHeight(img.getHeight() * scale);

        getChildren().add(view);

        setPrefSize(view.getFitWidth(), view.getFitHeight());
        setPickOnBounds(true);

        relocate(model.getPosition().getX(), model.getPosition().getY());

        enableDrag();
    }

    /** Convenience-Konstruktor mit Default-Scale 20 % */
    public FurnitureNode(FurnitureObject model, MainController mc) {
        this(model, mc, 0.20);
    }

    /* ------------------------------------------------------------------ */
    private void enableDrag() {
        setCursor(Cursor.MOVE);

        /* 1) Start – alte Werte puffern */
        addEventHandler(MouseEvent.MOUSE_PRESSED, ev -> {
            if (!ev.isPrimaryButtonDown()) return;
            dragStartX = ev.getSceneX();
            dragStartY = ev.getSceneY();
            oldModelX  = model.getPosition().getX();
            oldModelY  = model.getPosition().getY();
            toFront();
            ev.consume();
        });

        /* 2) Preview – verschieben per translate */
        addEventHandler(MouseEvent.MOUSE_DRAGGED, ev -> {
            double dx = ev.getSceneX() - dragStartX;
            double dy = ev.getSceneY() - dragStartY;
            setTranslateX(getTranslateX() + dx);
            setTranslateY(getTranslateY() + dy);
            dragStartX = ev.getSceneX();
            dragStartY = ev.getSceneY();
            ev.consume();
        });

        /* 3) Loslassen – Modell aktualisieren und Command anlegen */
        addEventHandler(MouseEvent.MOUSE_RELEASED, ev -> {
            double dx = getTranslateX();
            double dy = getTranslateY();
            if (dx == 0 && dy == 0) return;

            int newX = oldModelX + (int)Math.round(dx);
            int newY = oldModelY + (int)Math.round(dy);

            // ⚡️  Sofort ins Modell setzen:
            model.setPosition(new Coordinate(newX, newY));

            // ⚡️  Command für Undo/Redo
            MoveFurnitureCommand cmd = new MoveFurnitureCommand(
                mainController.getProjectService(),
                model,
                oldModelX, oldModelY,
                newX,      newY
            );
            // führen Sie cmd.execute() direkt aus, falls Ihr Controller das nicht tut:
            cmd.execute();
            mainController.execute(cmd);  // oder mainController.execute(cmd);

            // Reset und View aktualisieren
            setTranslateX(0);
            setTranslateY(0);
            refreshFromModel();

            ev.consume();
        });
    }

    /* ------------------------------------------------------------------ */

    public void refreshFromModel() {
        relocate(model.getPosition().getX(), model.getPosition().getY());
        setRotate(model.getRotation());
    }

    public FurnitureObject getModel() { return model; }
}
