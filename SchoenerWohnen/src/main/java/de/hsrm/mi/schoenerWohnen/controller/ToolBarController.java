package de.hsrm.mi.schoenerWohnen.controller;

import java.util.function.Consumer;

import de.hsrm.mi.schoenerWohnen.controller.CanvasController.ToolType;
import de.hsrm.mi.schoenerWohnen.gui.ToolBarPane;
import javafx.geometry.Side;

/**
 * Der ToolBarController verbindet die Werkzeugleiste (ToolBarPane)
 * mit der Logik im Canvas. Er reagiert auf Button-Klicks und
 * schaltet das aktuelle Werkzeug um.
 */
public class ToolBarController {

    private final ToolBarPane view;
    private final Runnable toggleFurniturePane;
    private final Consumer<ToolType> currentToolSetter;
    private final Runnable onDeleteSelected;
    private final CanvasController canvasController;
    private boolean furniturePaneVisible = false;
    MainController mainController;

    /**
     * Erstellt den Controller für die Werkzeugleiste.
     *
     * @param view                die grafische Oberfläche (Buttons etc.)
     * @param currentToolSetter   Funktion zum Setzen des aktuellen Werkzeugs
     * @param onDeleteSelected    Funktion zum Löschen des ausgewählten Objekts
     * @param toggleFurniturePane zeigt oder versteckt die Möbel-Palette
     * @param canvasController    verwaltet den Zeichenbereich
     * @param mainController      Hauptcontroller mit Etagen-Information
     */
    public ToolBarController(
            ToolBarPane view,
            Consumer<ToolType> currentToolSetter,
            Runnable onDeleteSelected,
            Runnable toggleFurniturePane,
            CanvasController canvasController, MainController mainController) {
        this.view = view;
        this.currentToolSetter = currentToolSetter;
        this.onDeleteSelected = onDeleteSelected;
        this.toggleFurniturePane = toggleFurniturePane;
        this.canvasController = canvasController;
        this.mainController = mainController;

        initListeners();
        updateFloorNavigationButtons(); // initialize button states
    }

    /**
     * Verbindet die Buttons mit ihrer Funktion.
     * Wird vom Konstruktor aufgerufen.
     */
    private void initListeners() {
        view.selectButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.selectButton.getStyleClass().add("active-tool");
            currentToolSetter.accept(ToolType.SELECT);
        });
        view.deleteButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.deleteButton.getStyleClass().add("active-tool");
            currentToolSetter.accept(ToolType.DELETE);
        });
        view.handButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.handButton.getStyleClass().add("active-tool");
            currentToolSetter.accept(ToolType.HAND);
        });

        view.grundrissDropButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.grundrissDropButton.getStyleClass().add("active-tool");
            view.grundrissMenu.show(view.grundrissDropButton, Side.BOTTOM, 0, 0);
        });
        view.wallDropdownButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.wallDropdownButton.getStyleClass().add("active-tool");
            view.wallMenu.show(view.wallDropdownButton, Side.BOTTOM, 0, 0);
        });

        view.wallButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.grundrissDropButton.getStyleClass().add("active-tool");
            currentToolSetter.accept(ToolType.WALL);
            view.updateGrundrissIcon("/img/icons/Wall.png");
        });

        view.raumButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.grundrissDropButton.getStyleClass().add("active-tool");
            currentToolSetter.accept(ToolType.ROOM);
            view.updateGrundrissIcon("/img/icons/Room.png");
        });

        view.etageButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.grundrissDropButton.getStyleClass().add("active-tool");
            view.updateGrundrissIcon("/img/icons/Etage.png");
            currentToolSetter.accept(ToolType.FLOOR);
        });

        view.socketButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.wallDropdownButton.getStyleClass().add("active-tool");
            view.updateDoorWindowSteckdoseIcon("/img/icons/Steckdose.png");
            currentToolSetter.accept(ToolType.SOCKET);
        });

        view.furnitureButton.setOnAction(e -> {
            furniturePaneVisible = !furniturePaneVisible;
            if (furniturePaneVisible) {
                view.resetToolButtonStyles();
                view.furnitureButton.getStyleClass().add("active-tool");
            } else {
                view.furnitureButton.getStyleClass().remove("active-tool");
            }
            toggleFurniturePane.run();
        });

        view.doorButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.wallDropdownButton.getStyleClass().add("active-tool");
            currentToolSetter.accept(ToolType.DOOR);
            view.updateDoorWindowSteckdoseIcon("/img/icons/Door.png");
        });

        view.windowButton.setOnAction(e -> {
            view.resetToolButtonStyles();
            view.wallDropdownButton.getStyleClass().add("active-tool");
            currentToolSetter.accept(ToolType.WINDOW);
            view.updateDoorWindowSteckdoseIcon("/img/icons/Window.png");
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

    /**
     * Aktiviert oder deaktiviert die Etagen-Buttons,
     * je nachdem, ob es eine vorherige oder nächste Etage gibt.
     */

    public void updateFloorNavigationButtons() {
        int total = mainController.getCurrentProject().getFloors().size();
        int index = canvasController.getCurrentFloorIndex();

        view.setPrevFloorButtonEnabled(index > 0);
        view.setNextFloorButtonEnabled(index < total - 1);
    }

}
