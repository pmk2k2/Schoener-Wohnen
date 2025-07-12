package de.hsrm.mi.schoenerWohnen.gui.comp;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.MoveFurnitureCommand;
import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.control.Button;

public class FurnitureNode extends Pane {

    private final FurnitureObject model;
    private final MainController mainController;
    private final ImageView view;
    private double dragStartX, dragStartY;
    private int oldModelX, oldModelY;
    public final Button rotateButton = new Button("↻");

    private static final double DEFAULT_SCALE = 0.2;

    public FurnitureNode(FurnitureObject model, MainController mainController, boolean fromPalette) {
        this.model = model;
        this.mainController = mainController;

        Image img = new Image(getClass().getResourceAsStream(model.getName()));
        view = new ImageView(img);
        view.setPickOnBounds(false);
        view.setMouseTransparent(true);

        if (fromPalette) {
            // Apply scale only when dragging from the palette
            double scale = DEFAULT_SCALE;
            view.setFitWidth(img.getWidth() * scale);
            view.setFitHeight(img.getHeight() * scale);

            model.setBreite((int) view.getFitWidth());
            model.setLaenge((int) view.getFitHeight());
        } else {
            // Use stored size when loading from model
            view.setFitWidth(model.getBreite());
            view.setFitHeight(model.getLaenge());
        }

        getChildren().add(view);

        rotateButton.setText("↻");
        rotateButton.setStyle("-fx-background-color: white; -fx-border-color: gray; -fx-font-size: 14px;");
        rotateButton.setVisible(false);
        rotateButton.setPickOnBounds(true);
        rotateButton.setMouseTransparent(false);

        rotateButton.setOnAction(ev -> {
            float newRotation = (model.getRotation() + 90) % 360;
            model.setRotation(newRotation);
            refreshFromModel();
            ev.consume();
        });

        double padding = 20;
        double paneWidth = view.getFitWidth() + padding;
        double paneHeight = view.getFitHeight() + padding;

        setPrefSize(paneWidth, paneHeight);
        setMinSize(paneWidth, paneHeight);
        setMaxSize(paneWidth, paneHeight);

        rotateButton.setLayoutX(paneWidth - 25);
        rotateButton.setLayoutY(5);
        getChildren().add(rotateButton);
        rotateButton.toFront();

        setPickOnBounds(true);
        setRotate(model.getRotation());

        relocate(model.getPosition().getX(), model.getPosition().getY());

        enableDrag();
    }

    public FurnitureNode(FurnitureObject model, MainController mc) {
        this(model, mc, false);
    }

    public void showRotateButton(boolean show) {
        rotateButton.setVisible(show);
    }

    private void enableDrag() {
        addEventHandler(MouseEvent.MOUSE_PRESSED, ev -> {
            if (fromRotateButton(ev))
                return;
            if (!ev.isPrimaryButtonDown())
                return;

            dragStartX = ev.getSceneX();
            dragStartY = ev.getSceneY();
            oldModelX = model.getPosition().getX();
            oldModelY = model.getPosition().getY();
            toFront();
            ev.consume();
        });

        addEventHandler(MouseEvent.MOUSE_DRAGGED, ev -> {
            if (fromRotateButton(ev))
                return;
            double dx = ev.getSceneX() - dragStartX;
            double dy = ev.getSceneY() - dragStartY;
            setTranslateX(getTranslateX() + dx);
            setTranslateY(getTranslateY() + dy);
            dragStartX = ev.getSceneX();
            dragStartY = ev.getSceneY();
            ev.consume();
        });

        addEventHandler(MouseEvent.MOUSE_RELEASED, ev -> {
            if (fromRotateButton(ev))
                return;

            double dx = getTranslateX();
            double dy = getTranslateY();
            if (dx == 0 && dy == 0)
                return;

            int newX = oldModelX + (int) Math.round(dx);
            int newY = oldModelY + (int) Math.round(dy);
            model.setPosition(new Coordinate(newX, newY));

            setTranslateX(0);
            setTranslateY(0);
            refreshFromModel();
            ev.consume();
        });
    }

    private boolean fromRotateButton(MouseEvent ev) {
        Node t = (Node) ev.getTarget();
        while (t != null) {
            if (t == rotateButton)
                return true;
            t = t.getParent();
        }
        return false;
    }

    public void refreshFromModel() {
        relocate(model.getPosition().getX(), model.getPosition().getY());
        setRotate(model.getRotation());
        view.setFitWidth(model.getBreite());
        view.setFitHeight(model.getLaenge());
    }

    public FurnitureObject getModel() {
        return model;
    }

}
