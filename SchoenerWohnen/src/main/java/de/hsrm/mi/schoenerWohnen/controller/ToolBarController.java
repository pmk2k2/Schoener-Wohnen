package de.hsrm.mi.schoenerWohnen.controller;

import java.util.function.Consumer;

import de.hsrm.mi.schoenerWohnen.controller.CanvasController.ToolType;
import de.hsrm.mi.schoenerWohnen.gui.ToolBarPane;
import javafx.geometry.Side;

public class ToolBarController {

    private final ToolBarPane view;
    private final Runnable toggleFurniturePane;
    private final Consumer<ToolType> currentToolSetter;
    private final Runnable onDeleteSelected;

    public ToolBarController(
            ToolBarPane view,
            Consumer<ToolType> currentToolSetter,
            Runnable onDeleteSelected,
            Runnable toggleFurniturePane
    ) {
        this.view = view;
        this.currentToolSetter = currentToolSetter;
        this.onDeleteSelected = onDeleteSelected;
        this.toggleFurniturePane = toggleFurniturePane;

        initListeners();
    }

    private void initListeners() {
        view.selectButton.setOnAction(e -> currentToolSetter.accept(ToolType.SELECT));
        view.handButton.setOnAction(e -> currentToolSetter.accept(ToolType.HAND));

        view.deleteButton.setOnAction(e ->
            currentToolSetter.accept(ToolType.DELETE)
        );

        view.grundrissDropButton.setOnAction(e ->
                view.grundrissMenu.show(view.grundrissDropButton, Side.BOTTOM, 0, 0));

        view.wallDropdownButton.setOnAction(e ->
                view.wallMenu.show(view.wallDropdownButton, Side.BOTTOM, 0, 0));

        view.wallButton.setOnAction(e -> {
            view.grundrissDropButton.setText("┃ >");
            currentToolSetter.accept(ToolType.WALL);
        });

        view.raumButton.setOnAction(e -> {
            view.grundrissDropButton.setText("▭ >");
            currentToolSetter.accept(ToolType.ROOM);
        });

        view.etageButton.setOnAction(e -> {
            view.grundrissDropButton.setText("⌂ >");
            currentToolSetter.accept(ToolType.FLOOR);
        });

        view.doorButton.setOnAction(e -> view.wallDropdownButton.setText("🚪 >"));
        view.windowButton.setOnAction(e -> view.wallDropdownButton.setText("⊞ >"));
        view.socketButton.setOnAction(e -> view.wallDropdownButton.setText("🔌 >"));

        view.furnitureButton.setOnAction(e -> toggleFurniturePane.run());
    }
}