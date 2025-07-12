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
    private final CanvasController canvasController;

    public ToolBarController(
            ToolBarPane view,
            Consumer<ToolType> currentToolSetter,
            Runnable onDeleteSelected,
            Runnable toggleFurniturePane,
            CanvasController canvasController) {
        this.view = view;
        this.currentToolSetter = currentToolSetter;
        this.onDeleteSelected = onDeleteSelected;
        this.toggleFurniturePane = toggleFurniturePane;
        this.canvasController = canvasController;

        initListeners();
        updateFloorNavigationButtons(); // initialize button states
    }

    private void initListeners() {
        view.selectButton.setOnAction(e -> currentToolSetter.accept(ToolType.SELECT));
        view.deleteButton.setOnAction(e -> currentToolSetter.accept(ToolType.DELETE));
        view.handButton.setOnAction(e -> currentToolSetter.accept(ToolType.HAND));

        view.grundrissDropButton.setOnAction(e -> view.grundrissMenu.show(view.grundrissDropButton, Side.BOTTOM, 0, 0));
        view.wallDropdownButton.setOnAction(e -> view.wallMenu.show(view.wallDropdownButton, Side.BOTTOM, 0, 0));

        view.wallButton.setOnAction(e -> {
            currentToolSetter.accept(ToolType.WALL);
            view.updateGrundrissIcon("/img/icons/Wall.png");
        });

        view.raumButton.setOnAction(e -> {
            currentToolSetter.accept(ToolType.ROOM);
            view.updateGrundrissIcon("/img/icons/Room.png");
        });

        view.etageButton.setOnAction(e -> {
            currentToolSetter.accept(ToolType.NONE);
            canvasController.addAndShowNewFloor();
            view.updateGrundrissIcon("/img/icons/Etage.png");
            updateFloorNavigationButtons();
        });

        view.furnitureButton.setOnAction(e -> toggleFurniturePane.run());

        view.doorButton.setOnAction(e -> {
            currentToolSetter.accept(ToolType.DOOR);
            view.updateDoorWindowSteckdoseIcon("/img/icons/Door.png");
        });

        view.windowButton.setOnAction(e -> {
            currentToolSetter.accept(ToolType.WINDOW);
            view.updateDoorWindowSteckdoseIcon("/img/icons/Window.png");
        });

        view.socketButton.setOnAction(e -> {
            currentToolSetter.accept(ToolType.STECKDOSE);
            view.updateDoorWindowSteckdoseIcon("/img/icons/Steckdose.png");
        });

        view.prevFloorButton.setOnAction(e -> {
            int current = canvasController.getCurrentFloorIndex();
            canvasController.showFloor(current - 1);
            updateFloorNavigationButtons();
        });

        view.nextFloorButton.setOnAction(e -> {
            int current = canvasController.getCurrentFloorIndex();
            canvasController.showFloor(current + 1);
            updateFloorNavigationButtons();
        });
    }

    public void updateFloorNavigationButtons() {
        int total = canvasController.getMainController().getCurrentProject().getFloors().size();
        int index = canvasController.getCurrentFloorIndex();

        view.setPrevFloorButtonEnabled(index > 0);
        view.setNextFloorButtonEnabled(index < total - 1);
    }

}
