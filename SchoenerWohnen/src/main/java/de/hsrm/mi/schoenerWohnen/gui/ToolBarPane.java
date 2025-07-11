package de.hsrm.mi.schoenerWohnen.gui;

import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class ToolBarPane extends Pane {

    public final Button selectButton = new Button();
    public final Button handButton = new Button();
    public final Button deleteButton = new Button("🗑️");
    public final Button grundrissDropButton = new Button(" ▦ >");
    public final Button wallDropdownButton = new Button("📏 >");
    public final Button furnitureButton = new Button("🛋");

    public final MenuItem etageButton = new MenuItem(" ⌂ Etage");
    public final MenuItem raumButton = new MenuItem(" ▭ Raum");
    public final MenuItem wallButton = new MenuItem(" ┃ Wand");

    public final MenuItem doorButton = new MenuItem(" 🚪 Tür");
    public final MenuItem windowButton = new MenuItem(" ⊞ Fenster");
    public final MenuItem socketButton = new MenuItem(" 🔌 Steckdose");

    public final ContextMenu grundrissMenu = new ContextMenu(etageButton, raumButton, wallButton);
    public final ContextMenu wallMenu = new ContextMenu(doorButton, windowButton, socketButton);

    public final Button prevFloorButton = new Button("⬆ Etage");
    public final Button nextFloorButton = new Button("⬇ Etage");

    public ToolBarPane() {
        this.getStyleClass().add("pane-style");

        Image iconZeiger = new Image(getClass().getResourceAsStream("/img/icons/select.png"));
        ImageView iconZeigerView = new ImageView(iconZeiger);
        iconZeigerView.setFitWidth(24);
        iconZeigerView.setFitHeight(24);
        selectButton.setGraphic(iconZeigerView);
        selectButton.setPrefSize(80, 60);

        Image iconDrag = new Image(getClass().getResourceAsStream("/img/icons/drag.png"));
        ImageView iconDragView = new ImageView(iconDrag);
        iconDragView.setFitWidth(24);
        iconDragView.setFitHeight(24);
        handButton.setGraphic(iconDragView);
        handButton.setPrefSize(80, 60);

        deleteButton.setPrefSize(80, 60);
        deleteButton.setStyle("-fx-font-size: 24px;");

        grundrissDropButton.setPrefSize(80, 60);
        grundrissDropButton.setStyle("-fx-font-size: 20px;");

        wallDropdownButton.setPrefSize(80, 60);
        wallDropdownButton.setStyle("-fx-font-size: 18px;");

        furnitureButton.setPrefSize(80, 60);
        furnitureButton.setStyle("-fx-font-size: 24px;");

        prevFloorButton.setPrefSize(80, 40);
        nextFloorButton.setPrefSize(80, 40);

        VBox buttons = new VBox(
                selectButton,
                handButton,
                deleteButton,
                grundrissDropButton,
                wallDropdownButton,
                furnitureButton,
                prevFloorButton,
                nextFloorButton);
        getChildren().add(buttons);
    }

    public void setPrevFloorButtonEnabled(boolean enabled) {
        prevFloorButton.setDisable(!enabled);
        prevFloorButton.setOpacity(enabled ? 1.0 : 0.5);
    }

    public void setNextFloorButtonEnabled(boolean enabled) {
        nextFloorButton.setDisable(!enabled);
        nextFloorButton.setOpacity(enabled ? 1.0 : 0.5);
    }
}
