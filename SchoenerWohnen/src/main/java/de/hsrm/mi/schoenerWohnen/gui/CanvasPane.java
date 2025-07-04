package de.hsrm.mi.schoenerWohnen.gui;

import java.util.Optional;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import javafx.scene.Node;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

public class CanvasPane extends Pane {
    private Project project;

    public enum ToolType {
        NONE,
        HAND,
        DELETE,
        WALL,
        ROOM,
        FLOOR,
    }

    private ToolType currentTool = ToolType.NONE;
    private Node selectedNode = null; // for select object
    private double dragStartX, dragStartY; // to know start-position of object for drag-drop tool "HAND"

    public CanvasPane() {
        setStyle("-fx-background-color: #f0f0f0;");
        setPrefSize(800, 800);

        setOnMouseClicked(e -> {
            if (e.getTarget() == this) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    public void setCurrentTool(ToolType tool) {
        this.currentTool = tool;
    }

    public Node getSelectedNode() {
        return selectedNode;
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
        makeSelectable(wall);
        getChildren().add(wall);
    }

    private void drawRoom(double x, double y) {
        Rectangle room = new Rectangle(x, y, 150, 100);
        room.setFill(Color.LIGHTBLUE);
        room.setStroke(Color.DARKBLUE);
        room.setStrokeWidth(2);
        makeSelectable(room);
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
                makeSelectable(floor);
                getChildren().add(floor);
            } catch (Exception ex) {
                System.out.println("Ungültiges Format: " + input);
            }
        });
    }

    private void makeSelectable(Node node) {
        node.setOnMouseClicked(e -> {
            e.consume();
            System.out.println("Objekt ausgewählt: " + node);

            if (currentTool == ToolType.DELETE) {
                getChildren().remove(node);
                System.out.println("Objekt gelöscht: " + node);
            } else {
                selectedNode = node;
            }
        });
    }

    private void unselectCurrent() {
        if (selectedNode != null) {
            selectedNode.setEffect(null);
            selectedNode = null;
        }
    }

    public void deleteSelected() {
        if (selectedNode != null) {
            getChildren().remove(selectedNode);
            selectedNode = null;
        }
    }

    public void setProject(Project project) {
        this.project = project;
    }
}