package de.hsrm.mi.schoenerWohnen.gui;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.gui.comp.FurnitureNode;
import de.hsrm.mi.schoenerWohnen.gui.comp.WallObjectNode;
import javafx.beans.property.DoubleProperty;
import javafx.geometry.Insets;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class CanvasPane extends Pane {

    private final Map<Node, Object> modelMap = new HashMap<>();

    private ScrollPane scrollPane;

    private double dragStartX, dragStartY;
    private double scrollStartHValue, scrollStartVValue;
    private Label floorLabel;

    public CanvasPane() {
        // setStyle("-fx-background-color: rgb(134, 134, 134);");
        setStyle("-fx-background-image: url('/img/Grid.png');" +
                "-fx-background-repeat: repeat;" +
                "-fx-background-size: auto;" +
                "-fx-background-color: rgb(255, 255, 255)");
        setMinSize(5000, 5000);

        setOnMousePressed(this::handleMousePressed);
        setOnMouseDragged(this::handleMouseDragged);

        this.floorLabel = new Label();
        floorLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        floorLabel.setLayoutX(10);
        floorLabel.setLayoutY(10);
        getChildren().add(floorLabel);
    }

    public void setScrollPane(ScrollPane scrollPane) {
        this.scrollPane = scrollPane;
    }

    private void handleMousePressed(MouseEvent e) {
        if (getCursor() == Cursor.HAND && scrollPane != null) {
            dragStartX = e.getSceneX();
            dragStartY = e.getSceneY();
            scrollStartHValue = scrollPane.getHvalue();
            scrollStartVValue = scrollPane.getVvalue();
        }
    }

    private void handleMouseDragged(MouseEvent e) {
        if (getCursor() == Cursor.HAND && scrollPane != null) {
            double deltaX = e.getSceneX() - dragStartX;
            double deltaY = e.getSceneY() - dragStartY;

            double width = scrollPane.getContent().getBoundsInLocal().getWidth();
            double height = scrollPane.getContent().getBoundsInLocal().getHeight();

            scrollPane.setHvalue(clamp(scrollStartHValue - deltaX / width));
            scrollPane.setVvalue(clamp(scrollStartVValue - deltaY / height));
        }
    }

    private double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public void registerNode(Node node, Object model) {
        modelMap.put(node, model);
    }

    public Map<Node, Object> getModelMap() {
        return Collections.unmodifiableMap(modelMap);
    }

    public void deleteNode(Node node) {
        getChildren().remove(node);
        modelMap.remove(node);
    }

    public void clearModelMap() {
        modelMap.clear();
    }

    public void refreshNode(PlanObject obj) {
        Node node = getNodeFor(obj);
        if (node instanceof FurnitureNode fn) {
            fn.refreshFromModel();
        } else if (node instanceof WallObjectNode won) {
            won.refreshFromModel();
        }
    }

    public Node getNodeFor(Object model) {
        for (Map.Entry<Node, Object> entry : modelMap.entrySet()) {
            if (entry.getValue() == model) {
                return entry.getKey();
            }
        }
        return null;
    }

    public void setFloorName(String name) {
        this.floorLabel.setText(name);
    }


    public void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Fehler");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public boolean showFloorSizeDialog(DoubleProperty width, DoubleProperty height) {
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
            return false;

        try {
            double w = Double.parseDouble(tfWidth.getText());
            double h = Double.parseDouble(tfHeight.getText());
            if (w <= 0 || h <= 0)
                throw new NumberFormatException();
            width.set(w);
            height.set(h);
            return true;
        } catch (NumberFormatException ex) {
            showError("Bitte gültige Zahlen > 0 eingeben.");
            return false;
        }
    }

    public boolean confirmDeleteFloor() {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
            "Alle Räume, Möbel und Wände dieser Etage werden gelöscht.",
            ButtonType.OK, ButtonType.CANCEL);
        a.setTitle("Etage löschen?");
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
