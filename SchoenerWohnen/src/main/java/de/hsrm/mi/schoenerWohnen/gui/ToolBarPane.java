package de.hsrm.mi.schoenerWohnen.gui;

import de.hsrm.mi.schoenerWohnen.controller.MainController;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class ToolBarPane extends Pane {

    public ToolBarPane() {
        Button selectButton = new Button ("...");
        Button handButton = new Button ("...");
        Button raum_wall_Button = new Button ("...");
        Button raumButton = new Button ("...");
        Button wallButton = new Button ("...");
        Button furnitureButton = new Button ("...");
        VBox raum_wall = new VBox(raumButton, wallButton);
        VBox buttons = new VBox(selectButton, handButton, raum_wall_Button, furnitureButton);
        getChildren().addAll(buttons);
    }
}
