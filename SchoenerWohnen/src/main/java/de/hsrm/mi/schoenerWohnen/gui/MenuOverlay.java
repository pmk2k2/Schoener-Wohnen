package de.hsrm.mi.schoenerWohnen.gui;

import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class MenuOverlay extends Pane {

    public MenuOverlay( ) {
        Button newButton = new Button ("New project");
        Button openButton = new Button ("Open");
        Button saveButton = new Button ("Save");
        Button exportButton = new Button ("Export");
        Button undoButton = new Button ("Undo");
        Button redoButton = new Button ("Redo");
        VBox buttons = new VBox(newButton, openButton, saveButton, exportButton, undoButton, redoButton);
        getChildren().addAll(buttons);
    }

}
