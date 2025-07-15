package de.hsrm.mi.schoenerWohnen.gui;

import java.util.List;

import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class ToolBarPane extends Pane {

    public final Button selectButton = new Button();
    public final Button handButton = new Button();
    public final Button deleteButton = new Button();
    public final Button grundrissDropButton = new Button();
    public final Button wallDropdownButton = new Button();
    public final Button furnitureButton = new Button();

    public final MenuItem etageButton = new MenuItem("Etage");
    public final MenuItem raumButton = new MenuItem("Raum");
    public final CustomMenuItem wallButton;

    public final MenuItem doorButton = new MenuItem("Tür");
    public final MenuItem windowButton = new MenuItem("Fenster");
    public final CustomMenuItem socketButton;

    public final ContextMenu grundrissMenu;
    public final ContextMenu wallMenu;

    public final Button prevFloorButton = new Button("⬇ Etage");
    public final Button nextFloorButton = new Button("⬆ Etage");

    public ToolBarPane() {
        wallButton   = createComingSoonItem("Wand");
        socketButton = createComingSoonItem("Steckdose");

        grundrissMenu = new ContextMenu(etageButton, raumButton, wallButton);
        wallMenu      = new ContextMenu(doorButton, windowButton, socketButton);

        this.getStyleClass().add("pane-style");

        styleIconButton(selectButton, "/img/icons/Cursor.png");
        styleIconButton(handButton, "/img/icons/Hand.png");
        styleIconButton(deleteButton, "/img/icons/Eraser.png");
        styleIconButton(grundrissDropButton, "/img/icons/Room.png");
        styleIconButton(wallDropdownButton, "/img/icons/Door.png");
        styleIconButton(furnitureButton, "/img/icons/Place_Mobel.png");

        List<Button> toolButtons = List.of(
                selectButton, handButton, deleteButton, grundrissDropButton,
                wallDropdownButton, furnitureButton);

        toolButtons.forEach(btn -> {
            btn.setPrefSize(80, 60);
            btn.getStyleClass().add("tool-button");
        });

        prevFloorButton.setPrefSize(80, 40);
        nextFloorButton.setPrefSize(80, 40);

        VBox buttons = new VBox(
                selectButton,
                handButton,
                deleteButton,
                grundrissDropButton,
                wallDropdownButton,
                furnitureButton,
                nextFloorButton,
                prevFloorButton);
        getChildren().add(buttons);

        grundrissDropButton.setOnMouseClicked(e -> {
            if (!grundrissMenu.isShowing()) {
                grundrissMenu.show(grundrissDropButton, Side.RIGHT, 0, 0);
            }
        });

        wallDropdownButton.setOnMouseClicked(e -> {
            if (!wallMenu.isShowing()) {
                wallMenu.show(wallDropdownButton, Side.RIGHT, 0, 0);
            }
        });
    }

    private CustomMenuItem createComingSoonItem(String text) {
        Label lbl = new Label(text);
        lbl.setOpacity(0.5);                
        Tooltip tooltip = new Tooltip("coming soon");
        tooltip.setShowDelay(Duration.ZERO);
        Tooltip.install(lbl, tooltip);


        CustomMenuItem item = new CustomMenuItem(lbl);
        item.setDisable(false);
        return item;
    }

    private void styleIconButton(Button button, String iconPath) {
        Image icon = new Image(getClass().getResourceAsStream(iconPath));
        ImageView view = new ImageView(icon);
        view.setFitWidth(32);
        view.setFitHeight(32);
        button.setGraphic(view);
    }

    public void updateGrundrissIcon(String iconPath) {
        Image icon = new Image(getClass().getResourceAsStream(iconPath));
        ImageView view = new ImageView(icon);
        view.setFitWidth(32);
        view.setFitHeight(32);
        grundrissDropButton.setGraphic(view);
    }

    public void updateDoorWindowSteckdoseIcon(String iconPath) {
        Image icon = new Image(getClass().getResourceAsStream(iconPath));
        ImageView view = new ImageView(icon);
        view.setFitWidth(32);
        view.setFitHeight(32);
        wallDropdownButton.setGraphic(view);
    }

    public void resetToolButtonStyles() {
        List<Button> toolButtons = List.of(
                selectButton, handButton, deleteButton,
                grundrissDropButton, wallDropdownButton);
        for (Button btn : toolButtons) {
            btn.getStyleClass().remove("active-tool");
        }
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
