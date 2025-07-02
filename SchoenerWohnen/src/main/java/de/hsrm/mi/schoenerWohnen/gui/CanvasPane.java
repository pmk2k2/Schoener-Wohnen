package de.hsrm.mi.schoenerWohnen.gui;

import java.util.Optional;

import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

public class CanvasPane extends Pane {

    public enum ToolType {
        NONE,
        WALL,
        ROOM,
        FLOOR
    }

    private ToolType currentTool = ToolType.NONE;

    public CanvasPane() {
        setStyle("-fx-background-color: #f0f0f0;");
        setPrefSize(800, 800);

        setOnMouseClicked(e -> handleMouseClick(e.getX(), e.getY()));
    }

    public void setCurrentTool(ToolType tool) {
        this.currentTool = tool;
    }

    private void handleMouseClick(double x, double y) {
        switch (currentTool) {
            case WALL -> drawWall(x, y);
            case ROOM -> drawRoom(x, y);
            case FLOOR -> promptFloor(x, y);
            default -> System.out.println("Kein Werkzeug aktiv.");
        }
    }

    private void drawWall(double x, double y) {
        Line wall = new Line(x, y, x + 100, y);
        wall.setStroke(Color.BLACK);
        wall.setStrokeWidth(4);
        getChildren().add(wall);
    }

    private void drawRoom(double x, double y) {
        Rectangle room = new Rectangle(x, y, 150, 100);
        room.setFill(Color.LIGHTBLUE);
        room.setStroke(Color.DARKBLUE);
        room.setStrokeWidth(2);
        getChildren().add(room);
    }

    private void promptFloor(double x, double y) {
        TextInputDialog dialog = new TextInputDialog("500x300");
        dialog.setHeaderText("Etage-Größe eingeben (z. B. 500x300):");
        dialog.setTitle("Etage erstellen");
        Optional<String> result = dialog.showAndWait();

        result.ifPresent(input -> {
            String[] parts = input.toLowerCase().split("x");
            try {
                double w = Double.parseDouble(parts[0].trim());
                double h = Double.parseDouble(parts[1].trim());
                Rectangle floor = new Rectangle(x, y, w, h);
                floor.setFill(Color.LIGHTGRAY);
                floor.setStroke(Color.DARKGRAY);
                floor.setStrokeWidth(1.5);
                getChildren().add(floor);
            } catch (Exception ex) {
                System.out.println("Ungültiges Format: " + input);
            }
        });
    }
}