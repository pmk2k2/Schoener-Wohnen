package de.hsrm.mi.schoenerWohnen.gui;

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
        Button chairButton = new Button("⑁");
        chairButton.setStyle("-fx-font-size: 24px;");
        chairButton.setPrefSize(80, 80);

        Button couchButton = new Button("🛋");
        couchButton.setStyle("-fx-font-size: 24px;");
        couchButton.setPrefSize(80, 80);

        Button bedButton = new Button("🛏");
        bedButton.setStyle("-fx-font-size: 24px;");
        bedButton.setPrefSize(80, 80);
        Button tableButton = new Button("🍽");
        tableButton.setStyle("-fx-font-size: 24px;");
        tableButton.setPrefSize(80, 80);

        VBox furnitureBox = new VBox(15, chairButton, couchButton, bedButton, tableButton);
        furnitureBox.setPadding(new Insets(20));
        furnitureBox.setStyle("-fx-background-color: #eee;");
        furnitureBox.setPrefWidth(200);
        furnitureBox.setAlignment(javafx.geometry.Pos.CENTER);

        getChildren().add(furnitureBox);

        Popup chairPopup = createImagePopup("/img/FurnitureObjektsPane/Stuhl/Stuhl", 3);
        Popup sofaPopup = createImagePopup("/img/FurnitureObjektsPane/Sofa_Sessel/Sofa", 5);
        Popup bedPopup = createImagePopup("/img/FurnitureObjektsPane/Bett/Bett", 6);
        Popup tablePopup = createImagePopup("/img/FurnitureObjektsPane/Tisch/Tisch", 3);


        chairButton.setOnAction(e -> togglePopup(chairPopup, chairButton, -100));
        couchButton.setOnAction(e -> togglePopup(sofaPopup, couchButton, -100));
        bedButton.setOnAction(e -> togglePopup(bedPopup, bedButton, -100));
        tableButton.setOnAction(e -> togglePopup(tablePopup, tableButton, -100)); // <-- neu

    }

    private Popup createImagePopup(String basePath, int count) {
        Popup popup = new Popup();
        VBox box = new VBox(5);
        box.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-border-color: black;");

        for (int i = 1; i <= count; i++) {
            String path = basePath + i + ".png";
            Image img   = new Image(getClass().getResourceAsStream(path));
            ImageView iv = new ImageView(img);
            iv.setFitWidth(80); iv.setFitHeight(80);

            Button btn  = new Button();
            btn.setGraphic(iv);
            btn.setStyle("-fx-background-color: transparent; -fx-padding: 5;");

            /* ⬇️  НОВОЕ: начинаем Drag & Drop */
            btn.setOnDragDetected(ev -> {
                Dragboard db = btn.startDragAndDrop(TransferMode.COPY);
                ClipboardContent cc = new ClipboardContent();
                cc.putString(path);              // кладём идентификатор
                db.setContent(cc);

                // красивый «превью-призрак»
                SnapshotParameters sp = new SnapshotParameters();
                sp.setFill(Color.TRANSPARENT);
                db.setDragView(iv.snapshot(sp, null));
                ev.consume();
            });

            /* прежний клик-выбор (оставляем) */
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
}