package de.hsrm.mi.schoenerWohnen.gui;

import de.hsrm.mi.schoenerWohnen.controller.MenuController;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

public class MenuOverlay extends Pane {
    private MenuController controller;

    public MenuOverlay(MenuController controller) {
        this.controller = controller;
    }

    public MenuOverlay() {

        Button fileButton = new Button(" File ");

        MenuItem newButton = new MenuItem("New project");
        MenuItem openButton = new MenuItem("Open");
        MenuItem saveButton = new MenuItem("Save");
        MenuItem exportButton = new MenuItem("Export");

        newButton.setOnAction(e -> controller.onNewProject());
        openButton.setOnAction(e -> controller.onOpen());
        saveButton.setOnAction(e -> controller.onSave());
        // export

        ContextMenu fileContextMenu = new ContextMenu(newButton, openButton, saveButton, exportButton);
        fileButton.setOnAction(e -> {
            fileContextMenu.show(fileButton, Side.BOTTOM, 0, 0);
        });

        Button undoButton = new Button("Undo");
        Button redoButton = new Button("Redo");

        undoButton.setOnAction(e -> controller.onUndo());
        redoButton.setOnAction(e -> controller.onRedo());

        HBox buttons = new HBox();
        buttons.getChildren().addAll(
                fileButton,
                undoButton,
                redoButton);

        getChildren().add(buttons);

    }

}
