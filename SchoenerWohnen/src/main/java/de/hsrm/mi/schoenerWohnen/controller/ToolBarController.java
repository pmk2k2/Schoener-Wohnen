package de.hsrm.mi.schoenerWohnen.controller;

import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;
import de.hsrm.mi.schoenerWohnen.gui.CanvasPane.ToolType;
import de.hsrm.mi.schoenerWohnen.gui.ToolBarPane;
import javafx.geometry.Side;

public class ToolBarController {

    private final ToolBarPane view;
    private final CanvasPane canvasPane;
    private final Runnable toggleFurniturePane;

    public ToolBarController(ToolBarPane view, CanvasPane canvasPane, Runnable toggleFurniturePane) {
        this.view = view;
        this.canvasPane = canvasPane;
        this.toggleFurniturePane = toggleFurniturePane;

        initListeners();
    }

    private void initListeners() {
        // Dropdown-Menü öffnen
        view.grundrissDropButton.setOnAction(e -> {
            view.grundrissMenu.show(view.grundrissDropButton, Side.BOTTOM, 0, 0);
        });

        view.wallDropdownButton.setOnAction(e -> {
            view.wallMenu.show(view.wallDropdownButton, Side.BOTTOM, 0, 0);
        });

        // Grundriss-Werkzeuge
        view.wallButton.setOnAction(e -> {
            view.grundrissDropButton.setText("┃ >");
            canvasPane.setCurrentTool(ToolType.WALL);
        });

        view.raumButton.setOnAction(e -> {
            view.grundrissDropButton.setText("▭ >");
            canvasPane.setCurrentTool(ToolType.ROOM);
        });

        view.etageButton.setOnAction(e -> {
            view.grundrissDropButton.setText("⌂ >");
            canvasPane.setCurrentTool(ToolType.FLOOR);
        });

        // Wandobjekte-Icons als Textupdate
        view.doorButton.setOnAction(e -> view.wallDropdownButton.setText("🚪 >"));
        view.windowButton.setOnAction(e -> view.wallDropdownButton.setText("⊞ >"));
        view.socketButton.setOnAction(e -> view.wallDropdownButton.setText("🔌 >"));

        // Möbel-Button
        view.furnitureButton.setOnAction(e -> toggleFurniturePane.run());
    }
}