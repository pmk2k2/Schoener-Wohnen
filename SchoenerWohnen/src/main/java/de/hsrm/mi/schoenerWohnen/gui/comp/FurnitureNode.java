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

    /* ----------------------------------------------------------- */
    private final FurnitureObject model;
    private final MainController  mainController;
    private final ImageView       view;
    private double dragStartX, dragStartY;
    private int    oldModelX,  oldModelY;
    public final Button rotateButton = new Button("↻");

    /* ----------------------------------------------------------- */

    public FurnitureNode(FurnitureObject model,
                     MainController mainController,
                     double scale) {

        this.model = model;
        this.mainController = mainController;

        Image img = new Image(getClass().getResourceAsStream(model.getName()));
        view = new ImageView(img);
        view.setFitWidth(img.getWidth() * scale);
        view.setFitHeight(img.getHeight() * scale);

        view.setPickOnBounds(false); // Bild soll nicht Klicks blockieren
        view.setMouseTransparent(true);

        getChildren().add(view);

        // 🟢 Button-Stil und Position
        rotateButton.setText("↻");
        rotateButton.setStyle("-fx-background-color: white; -fx-border-color: gray; -fx-font-size: 14px;");
        rotateButton.setVisible(false); // erst sichtbar bei Bedarf
        rotateButton.setPickOnBounds(true); // wichtig
        rotateButton.setMouseTransparent(false); // sicherheitshalber

        rotateButton.setOnAction(ev -> {
                    float newRotation = (model.getRotation() + 90) % 360;
                    model.setRotation(newRotation);
                    System.out.print("rot" + newRotation);
                    refreshFromModel();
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


    /** Convenience-Konstruktor mit Default-Scale 20 % */
    public FurnitureNode(FurnitureObject model, MainController mc) {
        this(model, mc, 0.20);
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
            double dx = getTranslateX();
            double dy = getTranslateY();
            if (dx == 0 && dy == 0) return;
        
            int newX = oldModelX + (int) Math.round(dx);
            int newY = oldModelY + (int) Math.round(dy);
            model.setPosition(new Coordinate(newX, newY));
        
            setTranslateX(0);
            setTranslateY(0);
            refreshFromModel();
            ev.consume();
        });
        
    }


    /* вспомогательная проверка */
    private boolean fromRotateButton(MouseEvent ev) {
        Node t = (Node) ev.getTarget();
        // сам rotateButton или любой его потомок
        while (t != null) {
            if (t == rotateButton) return true;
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
}
