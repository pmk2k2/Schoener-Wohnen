package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleEngine;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Wall;
import de.hsrm.mi.schoenerWohnen.persistence.FileProjectRepository;
import de.hsrm.mi.schoenerWohnen.persistence.ProjectRepository;

/**
 * Verwaltet das aktuelle Projekt, führt Validierungen und Befehle aus
 * und bietet Funktionen zum Speichern, Laden und Bearbeiten von Projektinhalten.
 */
public class ProjectService {

    private final ProjectRepository repo;
    private final RuleEngine ruleEngine;
    private CommandManager cmdMgr;
    private Project currentProject;


    /**
     * Erstellt einen neuen ProjectService mit internem Repository, Regelwerk und Kommandomanager.
     */
    public ProjectService() {
        this.repo = new FileProjectRepository();
        this.ruleEngine = new RuleEngine();
        this.cmdMgr = new CommandManager(20);
    }


    /**
     * Gibt den Kommandomanager für Undo/Redo zurück.
     *
     * @return Der CommandManager
     */
    public CommandManager getCommandManager() {
        return cmdMgr;
    }


    /**
     * Erstellt ein neues Projekt mit dem gegebenen Namen.
     * Setzt es als aktuelles Projekt und initialisiert den Kommandomanager.
     *
     * @param name Projektname
     */
    public void createNewProject(String name) {
        currentProject = new Project(name);
        if (cmdMgr != null) cmdMgr.clearAll();
        this.currentProject = new Project(name);
        this.cmdMgr = new CommandManager(20);
    }


    /**
     * Gibt das aktuell geladene Projekt zurück.
     *
     * @return Das aktuelle Projekt oder {@code null}
     */
    public Project getCurrentProject() {
        return currentProject;
    }


    /**
     * Speichert das aktuelle Projekt im zugewiesenen Dateipfad.
     * Falls kein Pfad gesetzt ist, wird ein Standardpfad generiert.
     */
    public void save() {
        if (currentProject != null) {
            Path path = currentProject.getFilePath();

            if (path == null) {
                path = Path.of("saves", currentProject.getName() + ".json");
                currentProject.setFilePath(path);
            }

            repo.save(currentProject, path);
            System.out.println("Projekt gespeichert: " + path.toAbsolutePath());
        } else {
            System.out.println("currentProject=0");
        }
    }


    /**
     * Speichert das Projekt explizit unter einem angegebenen Pfad.
     *
     * @param path Zielpfad für die Projektdatei
     */
    public void saveToPath(Path path) {
        if (currentProject != null) {
            currentProject.setFilePath(path);
            repo.save(currentProject, path);
            System.out.println("Projekt gespeichert unter: " + path.toAbsolutePath());
        } else {
            System.out.println("currentProject=0");
        }
        if (currentProject == null) return;
        path = Path.of("saves", currentProject.getName() + ".json");
        repo.save(currentProject, path);
    }


    /**
     * Lädt ein Projekt von einer angegebenen Datei.
     *
     * @param pathString Pfad zur Projektdatei
     */
    public void load(String pathString) {
        Optional<Project> result = repo.load(Path.of(pathString));
        result.ifPresent(p -> currentProject = p);
    }


    /**
     * Validiert einen neuen Raum unter Berücksichtigung der Etage.
     * Der Raum wird temporär hinzugefügt und wieder entfernt.
     *
     * @param room  Raumobjekt
     * @param floor Ziel-Etage oder {@code null} für Root
     * @return Liste von Regelverletzungen
     */
    public List<RuleViolation> validateNewRoom(Room room, @Nullable Floor floor) {

        boolean alreadyInside =
            getCurrentProject().getRooms().contains(room) ||
            getCurrentProject().getFloors().stream().anyMatch(f -> f.getRooms().contains(room));

        return simulateAddThenValidate(
            () -> {  if (!alreadyInside) {
                if (floor == null) {
                    currentProject.addRoom(room, floor);
                } else {
                    floor.addRoom(room);
                }} 
            },
            () -> {    if (!alreadyInside) {
                if (floor == null) {
                    currentProject.removeRoom(room);
                } else {
                    floor.removeRoom(room);
                }}
            });
    }



    /**
     * Validiert ein Möbel- oder Wandobjekt hinsichtlich Regeln und Raumzuordnung.
     *
     * @param obj Das zu validierende Objekt
     * @return Liste von Regelverletzungen
     */
    public List<RuleViolation> validateFurniture(PlanObject obj) {

        if (currentProject == null) return List.of();

        Room host = findRoom(obj.getRoomId());
        if(host == null) {
            List<RuleViolation> v = new ArrayList<>();
             v.add(new RuleViolation("Möbel muss in einem Raum platziert sein", obj));
             return v;
        }


        boolean alreadyInside = host.getPlanObjects().contains(obj);

        return simulateAddThenValidate(
            () -> { if (!alreadyInside) host.addPlanObject(obj); },
            () -> { if (!alreadyInside) host.removePlanObject(obj); });
    }



    /**
     * Validiert eine Etage vor dem Hinzufügen.
     *
     * @param floor Die Etage
     * @return Liste von Regelverletzungen
     */
    public List<RuleViolation> validateFloor(Floor floor) {
        return simulateAddThenValidate(() -> currentProject.getFloors().add(floor), () -> currentProject.getFloors().remove(floor));
    }


    /**
     * Führt eine Aktion temporär aus, validiert danach und macht sie rückgängig.
     *
     * @param addAction    Logik zum temporären Hinzufügen
     * @param removeAction Logik zum Zurücksetzen
     * @return Liste von Regelverletzungen
     */
    private List<RuleViolation> simulateAddThenValidate(Runnable addAction, Runnable removeAction) {
        if (currentProject == null) return List.of();
        addAction.run();
        List<RuleViolation> result = ruleEngine.validate(currentProject);
        removeAction.run();
        return result;
    }

    /**
     * Führt eine Aktion aus und validiert anschließend das gesamte Projekt.
     *
     * @param action Die Aktion
     * @return Liste von Regelverletzungen
     */
    private List<RuleViolation> safelyExecute(Runnable action) {
        if (currentProject == null) return List.of();
        action.run();
        return ruleEngine.validate(currentProject);
    }


    /**
     * Fügt einen Raum dauerhaft dem Projekt hinzu.
     *
     * @param room    Raumobjekt
     * @param toFloor Ziel-Etage oder {@code null}
     */
    public void commitRoom(Room room, @Nullable Floor toFloor) {
        if (currentProject == null) return;
        currentProject.addRoom(room, toFloor);
    }

    public void commitWall(Wall wall) {}


    /**
     * Fügt eine Etage dem Projekt hinzu.
     *
     * @param floor Die Etage
     */
    public void commitFloor(Floor floor) {
        if (currentProject != null) currentProject.addFloor(floor);
    }


    /**
     * Entfernt einen Raum aus dem Projekt.
     *
     * @param r Raum
     * @return Regelverletzungen nach Entfernung
     */
    public List<RuleViolation> removeRoom(Room r) {
        return safelyExecute(() -> currentProject.removeRoom(r));
    }



    public List<RuleViolation> removeWall(Wall w) { return null; }


    /**
     * Entfernt eine Etage aus dem Projekt.
     *
     * @param floor Etage
     * @return Regelverletzungen nach Entfernung
     */
    public List<RuleViolation> removeFloor(Floor floor) {
        return safelyExecute(() -> currentProject.removeFloor(floor));
    }


    /**
     * Führt einen Undo-Schritt im Projekt aus.
     */
    public void undo() {
        if (cmdMgr != null) cmdMgr.undo();
    }


    /**
     * Führt einen Redo-Schritt im Projekt aus.
     */
    public void redo() {
        if (cmdMgr != null) cmdMgr.redo();
    }
    

    /**
     * Führt einen Befehl über den Kommandomanager aus.
     *
     * @param command Der auszuführende Befehl
     */
    public void execute(Command command) {
        cmdMgr.executeCommand(command);
    }


    /**
     * Sucht einen Raum anhand seiner UUID im Projekt.
     *
     * @param roomId Raum-ID
     * @return Gefundener Raum oder {@code null}
     */
    private @Nullable Room findRoom(UUID roomId) {
        if (roomId == null || currentProject == null) return null;

        Room r = currentProject.getRooms().stream()
                    .filter(room -> room.getId().equals(roomId))
                    .findFirst()
                    .orElse(null);
        if (r != null) return r;

        return currentProject.getFloors().stream()
                .flatMap(f -> f.getRooms().stream())
                .filter(room -> room.getId().equals(roomId))
                .findFirst()
                .orElse(null);
    }

    
}
