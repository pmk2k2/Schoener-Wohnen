package de.hsrm.mi.schoenerWohnen.gui;

import java.util.List;

import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Popup;

public class FurnitureObjectPane extends Pane {

    public FurnitureObjectPane() {
        this.getStyleClass().add("pane-style");

        Button chairButton = new Button();
        setIcon(chairButton, "/img/icons/Chair.png");

        Button couchButton = new Button();
        setIcon(couchButton, "/img/icons/Couch.png");

        Button bedButton = new Button();
        setIcon(bedButton, "/img/icons/Bed.png");
        Button tableButton = new Button();
        setIcon(tableButton, "/img/icons/Table.png");

        List<Button> furnitureButtons = List.of(chairButton, couchButton, bedButton, tableButton);

        furnitureButtons.forEach(btn -> {
            btn.setPrefSize(80, 80);
            btn.getStyleClass().add("tool-button");
        });

        VBox furnitureBox = new VBox(15, chairButton, couchButton, bedButton, tableButton);
        furnitureBox.setPadding(new Insets(20));
        furnitureBox.setPrefWidth(200);
        furnitureBox.setAlignment(javafx.geometry.Pos.CENTER);

        getChildren().add(furnitureBox);

        Popup chairPopup = createImagePopup("/img/FurnitureObjektsPane/Stuhl/Stuhl", 3);
        Popup sofaPopup = createImagePopup("/img/FurnitureObjektsPane/Sofa_Sessel/Sofa", 5);
        Popup bedPopup = createImagePopup("/img/FurnitureObjektsPane/Bett/Bett", 6);
        Popup tablePopup = createImagePopup("/img/FurnitureObjektsPane/Tisch/Tisch", 3);

        chairButton.setOnAction(e -> togglePopupWithStyle(chairPopup, chairButton, -100));
        couchButton.setOnAction(e -> togglePopupWithStyle(sofaPopup, couchButton, -100));
        bedButton.setOnAction(e -> togglePopupWithStyle(bedPopup, bedButton, -100));
        tableButton.setOnAction(e -> togglePopupWithStyle(tablePopup, tableButton, -100));

    }

    private Popup createImagePopup(String basePath, int count) {
        Popup popup = new Popup();
        VBox box = new VBox(5);

        box.getStyleClass().add("pop-up-background");

        for (int i = 1; i <= count; i++) {
            String path = basePath + i + ".png";
            Image img = new Image(getClass().getResourceAsStream(path));
            ImageView iv = new ImageView(img);
            iv.setFitWidth(80);
            iv.setFitHeight(80);

            Button btn = new Button();
            btn.setGraphic(iv);
            btn.getStyleClass().add("pop-up-button");

            /* ⬇️ NEU: Drag & Drop starten */
            btn.setOnDragDetected(ev -> {
                Dragboard db = btn.startDragAndDrop(TransferMode.COPY);
                ClipboardContent cc = new ClipboardContent();
                cc.putString(path); // Identifikator ablegen
                db.setContent(cc);

                // schöners «превью-призрак»
                SnapshotParameters sp = new SnapshotParameters();
                sp.setFill(Color.TRANSPARENT);
                db.setDragView(iv.snapshot(sp, null));
                ev.consume();
            });

            /* bisherige Klick-Auswahl (beibehalten) */
            btn.setOnAction(e -> {
                System.out.println("Gewählt: " + path);
                popup.hide();
            });
            box.getChildren().add(btn);
        }
        popup.getContent().add(box);
        return popup;
    }

    private void togglePopup(Popup popup, Button button, double xOffset) {
        if (!popup.isShowing()) {
            Bounds bounds = button.localToScreen(button.getBoundsInLocal());
            popup.show(button, bounds.getMinX() + xOffset, bounds.getMinY());
        } else {
            popup.hide();
        }
    }

    private void setIcon(Button button, String iconPath) {
        Image icon = new Image(getClass().getResourceAsStream(iconPath));
        ImageView view = new ImageView(icon);
        view.setFitWidth(40);
        view.setFitHeight(40);
        button.setGraphic(view);
    }

    private void togglePopupWithStyle(Popup popup, Button button, double xOffset) {
        if (!popup.isShowing()) {
            Bounds bounds = button.localToScreen(button.getBoundsInLocal());
            popup.show(button, bounds.getMinX() + xOffset, bounds.getMinY());
            button.getStyleClass().add("active-tool");
            popup.setOnHidden(e -> button.getStyleClass().remove("active-tool"));
        } else {
            popup.hide();
        }
    }
}