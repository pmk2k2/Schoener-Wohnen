package de.hsrm.mi.schoenerWohnen.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import javax.imageio.ImageIO;

import de.hsrm.mi.schoenerWohnen.gui.CanvasPane;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class MenuController {
    private final Stage ownerStage;
    private final MainController mainController;

    public MenuController(Stage ownerStage, MainController mainController) {
        this.ownerStage = ownerStage;
        this.mainController = mainController;
    }

    public void newProject() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Neues Projekt speichern unter...");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON-Dateien", "*.json"));
        fileChooser.setInitialFileName("neues_projekt.json");

        File selectedFile = fileChooser.showSaveDialog(ownerStage);
        if (selectedFile != null) {
            String filename = selectedFile.getName().replace(".json", "");
            Path path = selectedFile.toPath();

            mainController.createNewProject(filename);
            mainController.getCurrentProject().setFilePath(path);

            System.out.println("Neues Projekt erstellt: " + filename + " unter " + path.toAbsolutePath());
        } else {
            System.out.println("Projekt-Erstellung abgebrochen.");
        }
    }

    public void onNewProject() {
        mainController.createNewProject("New Project");
    }

    public void onSave() {
        var service = mainController.getProjectService();

        if (service.getCurrentProject() != null) {
            service.save();
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Projekt speichern");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON-Dateien", "*.json"));
        fileChooser.setInitialFileName("neues_projekt.json");

        File file = fileChooser.showSaveDialog(ownerStage);
        if (file != null) {
            Path path = file.toPath();
            String projectName = file.getName().replace(".json", "");

            service.createNewProject(projectName);
            service.getCurrentProject().setFilePath(path);

            service.saveToPath(path);
        } else {
            System.out.println("Speichern abgebrochen.");
        }
        mainController.saveProject();
    }

    public void onOpen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Projekt öffnen");
        var file = chooser.showOpenDialog(ownerStage);
        if (file != null) {
            mainController.loadProject(file.getAbsolutePath());
            mainController.refreshView();

        }
    }

    public void onUndo() {
        //mainController.undo();
    }

    public void onRedo() {
        //mainController.redo();
    }

    public void onExport(CanvasPane canvas) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export als PNG");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Bild", "*.png"));
        fileChooser.setInitialFileName("export.png");

        File file = fileChooser.showSaveDialog(ownerStage);
        if (file != null) {
            exportAsPng(canvas, file);
        }
    }

    public void exportAsPng(Node node, File outputFile) {
        WritableImage image = node.snapshot(new SnapshotParameters(), null);
        try {
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", outputFile);
            System.out.println("Export erfolgreich: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Fehler beim Export: " + e.getMessage());
        }
    }

}
