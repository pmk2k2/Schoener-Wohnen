package de.hsrm.mi.schoenerWohnen.gui;

import de.hsrm.mi.schoenerWohnen.controller.MenuController;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;

public class MenuOverlay extends Pane {
    private final MenuController controller;
    private CanvasPane canvasPane;

    public MenuOverlay(MenuController controller) {
        this.getStyleClass().add("menu-overlay");
        this.controller = controller;

        Button fileButton = new Button(" File ");
        fileButton.setPrefSize(80, 60);

        MenuItem newButton = new MenuItem("New project");
        MenuItem openButton = new MenuItem("Open");
        MenuItem saveButton = new MenuItem("Save");
        MenuItem exportButton = new MenuItem("Export");

        newButton.setOnAction(e -> controller.newProject());
        openButton.setOnAction(e -> controller.onOpen());
        saveButton.setOnAction(e -> controller.onSave());
        exportButton.setOnAction(e -> {
            if (canvasPane != null) {
                controller.onExport(canvasPane);
            } else {
                System.err.println("canvasPane is null");
            }
        });

        ContextMenu fileContextMenu = new ContextMenu(newButton, openButton, saveButton, exportButton);
        fileButton.setOnAction(e -> {
            fileContextMenu.show(fileButton, Side.BOTTOM, 0, 0);
        });

        Button undoButton = new Button("Undo");
        Button redoButton = new Button("Redo");
        undoButton.setPrefSize(80, 60);
        redoButton.setPrefSize(80, 60);

        undoButton.setOnAction(e -> controller.onUndo());
        redoButton.setOnAction(e -> controller.onRedo());

        HBox buttons = new HBox();
        buttons.getStyleClass().add("menu-buttons");
        buttons.getChildren().addAll(
                fileButton,
                undoButton,
                redoButton);

        getChildren().add(buttons);

    }

    public void setCanvasPane(CanvasPane canvasPane) {
        this.canvasPane = canvasPane;
    }

}
