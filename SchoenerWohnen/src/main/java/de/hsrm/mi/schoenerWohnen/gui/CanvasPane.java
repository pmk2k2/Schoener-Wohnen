package de.hsrm.mi.schoenerWohnen.gui;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.Node;
import javafx.scene.layout.Pane;

public class CanvasPane extends Pane {

    private final Map<Node, Object> modelMap = new HashMap<>();

    public CanvasPane() {
        setStyle("-fx-background-color:rgb(134, 134, 134);");
        setPrefSize(1600, 1000);
    }


    public void registerNode(Node node, Object model) {
        modelMap.put(node, model);
    }

    public Map<Node, Object> getModelMap() {
        return Collections.unmodifiableMap(modelMap);
    }

    public void deleteNode(Node node) {
        getChildren().remove(node);
        modelMap.remove(node);
    }

    public void clearModelMap() {
        modelMap.clear();
    }
}
