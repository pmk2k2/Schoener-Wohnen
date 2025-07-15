package de.hsrm.mi.schoenerWohnen.controller;

import java.util.List;
import java.util.stream.Collectors;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddFloorCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddFurnitureCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddRoomCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.RemoveFurnitureCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;
import javafx.scene.control.Alert;


/**
 * Der MainController verwaltet die zentrale Anwendungslogik,
 * koordiniert Canvas-, Toolbar- und Projektservice-Komponenten
 * und übernimmt Befehlsausführung sowie Validierung und Anzeige.
 */
public class MainController {

    private final ProjectService projectService;
    private CanvasController canvasController;
    private ToolBarController toolBarController;


    /**
     * Erstellt einen neuen MainController mit initialisiertem ProjectService.
     */
    public MainController() {
        this.projectService = new ProjectService();
    }


    /**
     * Erstellt ein neues Projekt mit dem angegebenen Namen.
     *
     * @param name Projektname
     */
    public void createNewProject(String name) {
        projectService.createNewProject(name);
    }


    /**
     * Speichert das aktuelle Projekt.
     */
    public void saveProject() {
        projectService.save();
    }


    /**
     * Lädt ein Projekt von einem Dateipfad und zeigt es an.
     *
     * @param path Pfad zur Projektdatei
     */
    public void loadProject(String path) {
        projectService.load(path);
        refreshView();

        if (!getCurrentProject().getFloors().isEmpty() && canvasController != null) {
        canvasController.showFloor(0);
        }
    }


    /**
     * Validiert einen Raum innerhalb einer bestimmten Etage.
     *
     * @param room   Der zu validierende Raum
     * @param target Ziel-Etage
     * @return Liste von Regelverletzungen (ggf. leer)
     */
    public List<RuleViolation> validateRoom(Room room, Floor target) {
        return projectService.validateNewRoom(room, target);
    }


    /**
     * Fügt einen Raum dauerhaft dem Projekt hinzu (mit Undo/Redo-Unterstützung).
     *
     * @param room         Der Raum
     * @param targetFloor  Ziel-Etage
     */
    public void commitRoom(Room room, Floor targetFloor) {
        execute(new AddRoomCommand(projectService, room, targetFloor));
    }


    /**
     * Fügt ein Möbelobjekt einem Raum hinzu.
     *
     * @param furn Das Möbelobjekt
     * @param r    Zielraum
     */
    public void commitFurniture(PlanObject furn, Room r) {
        execute(new AddFurnitureCommand(projectService, furn, r));
        
    }


    /**
     * Entfernt ein Möbel- oder Planobjekt aus dem Projekt.
     *
     * @param furn Das zu entfernende Objekt
     */
    public void removePlanObjekte(PlanObject furn) {
        execute(new RemoveFurnitureCommand(projectService, furn));
    }


    /**
     * Validiert ein Möbelobjekt hinsichtlich Platzierung und Regeln.
     *
     * @param object Möbel oder Wandobjekt
     * @return Liste von Regelverletzungen
     */
    public List<RuleViolation> validateFurniture(PlanObject object) {
        return projectService.validateFurniture(object);
    }


    /**
     * Fügt eine Etage dem Projekt hinzu.
     *
     * @param f Neue Etage
     */
    public void commitFloor(Floor f) {
        execute(new AddFloorCommand(projectService, f));
        
    }


    /**
     * Führt einen Befehl aus (z. B. Hinzufügen oder Löschen), mit Undo/Redo-Unterstützung.
     *
     * @param command Der auszuführende Befehl
     */
    public void execute(Command command) {
        projectService.execute(command);
    }


    /**
     * Zeigt eine Liste von Regelverletzungen in einem Dialogfenster an.
     *
     * @param violations Liste der Regelverletzungen
     */
    public void showViolations(List<RuleViolation> violations) {
        if (violations == null || violations.isEmpty()) return;

        String msg = violations.stream()
            .map(RuleViolation::getMessage)
            .collect(Collectors.joining("\n"));

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Regelverletzung");
        alert.setHeaderText("Ungültige Aktion");
        alert.setContentText(msg);
        alert.showAndWait();

    }


    /**
     * Aktualisiert die Ansicht mit dem aktuellen Projektinhalt.
     */
    public void refreshView() {
        if (canvasController != null && getCurrentProject() != null) {
            canvasController.setProject(getCurrentProject());
            if (!getCurrentProject().getFloors().isEmpty()) {
            canvasController.showFloor(
                Math.max(0, canvasController.getCurrentFloorIndex())
            );
            }
        }
        
    }


    /**
     * Setzt die Referenzen auf Canvas- und Toolbar-Controller.
     *
     * @param canvasController    Der Canvas-Controller
     * @param toolBarController   Der Toolbar-Controller
     */
    public void setControllers(CanvasController canvasController,ToolBarController toolBarController) {
        this.canvasController = canvasController;
        this.toolBarController = toolBarController;

    }


    /**
     * Gibt das aktuell geladene Projekt zurück.
     *
     * @return Projektinstanz
     */
    public Project getCurrentProject() {
        return projectService.getCurrentProject();
    }


    /**
     * Gibt den verwendeten ProjectService zurück.
     *
     * @return ProjectService-Instanz
     */
    public ProjectService getProjectService() {
       return projectService;
    }


    /**
     * Aktualisiert eine visuelle Darstellung eines bestimmten Planobjekts im Canvas.
     *
     * @param furniture Planobjekt, das aktualisiert werden soll
     */
    public void refreshNode(PlanObject furniture) {
       canvasController.getCanvas().refreshNode(furniture);
    }


    /**
     * Führt einen Undo-Schritt aus und aktualisiert die Ansicht.
     */
    public void undo() {
        projectService.getCommandManager().undo();
        refreshView();
        
    }

    /**
     * Führt einen Redo-Schritt aus und aktualisiert die Ansicht.
     */
    public void redo() {
        projectService.getCommandManager().redo();
        refreshView();
    }


    /**
     * Gibt den aktuell gesetzten ToolbarController zurück.
     *
     * @return ToolBarController oder null
     */
    public ToolBarController getToolBarController() {
       return toolBarController;
    }


    /**
     * Aktualisiert die Anzeige der derzeit sichtbaren Etage.
     */
    public void refreshFloor() {
        if (canvasController != null && getCurrentProject() != null) {
            canvasController.showFloor(canvasController.getCurrentFloorIndex());
        }
    }

}
