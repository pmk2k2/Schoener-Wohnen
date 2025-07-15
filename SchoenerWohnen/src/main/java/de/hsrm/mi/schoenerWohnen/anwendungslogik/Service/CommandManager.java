package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.CompositeCommand;


/**
 * Der CommandManager verwaltet ausführbare Befehle nach dem Command-Pattern
 * mit Unterstützung für Undo, Redo und zusammengesetzte Befehle (Composites).
 */
public class CommandManager {
    private Deque<Command> undoStack;
    private Deque<Command> redoStack;
    private final int maxHistorySize;
    private CompositeCommand currentComposite = null;


    /**
     * Erstellt einen neuen {@code CommandManager} mit festgelegter Historiengröße.
     *
     * @param maxHistorySize Maximale Anzahl gespeicherter Undo-/Redo-Schritte
     */
    public CommandManager(int maxHistorySize) {
        this.maxHistorySize = Math.max(1, maxHistorySize);
        System.out.println(String.format("Initialized CommandManager with history size %d", this.maxHistorySize));
        this.undoStack = new ArrayDeque<>();
        this.redoStack = new ArrayDeque<>();
    }


    /**
     * Führt einen Befehl aus und speichert ihn in der Undo-Historie.
     * Bei aktiver Composite-Aufzeichnung wird der Befehl dort gesammelt.
     *
     * @param command Der auszuführende Befehl
     * @throws RuntimeException falls die Ausführung fehlschlägt
     */
    public synchronized void executeCommand(Command command) {
        Objects.requireNonNull(command, "Command cannot be null");
        try {
            command.execute();

            if (currentComposite != null) {
                currentComposite.add(command);
            } else {
                pushToUndo(command);
            }

            redoStack.clear();
            System.out.println(String.format("Executed command %s", command.getClass().getSimpleName()));
        } catch (Exception e) {
            System.out.println(String.format("Error executing command %s, %s, %s", command.getClass().getSimpleName(),
                    e.getMessage(), e));
            throw e;
        }
    }


    /**
     * Macht den letzten ausgeführten Befehl rückgängig.
     *
     * @return {@code true}, wenn ein Undo erfolgreich war, sonst {@code false}
     */
    public synchronized boolean undo() {
        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo");
            return false;
        }
        Command command = undoStack.pop();
        try {
            command.undo();
            pushToRedo(command);
            System.out.println(String.format("Undid command %s", command.getClass().getSimpleName()));
            return true;
        } catch (Exception e) {
            System.out.println(String.format("Error undoing command %s: %s", command.getClass().getSimpleName(),
                    e.getMessage(), e));
            return false;
        }
    }


    /**
     * Wiederholt den zuletzt rückgängig gemachten Befehl.
     */
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.redo();
            undoStack.push(command);
            System.out.println("redo");
        } else {
            System.out.println("redoStack is empty");
        }
    }


    /**
     * Löscht Undo- und Redo-Historie.
     */
    public synchronized void clearHistory() {
        undoStack.clear();
        redoStack.clear();
        System.out.println("Cleared command history");
    }


    /**
     * Fügt einen Befehl zum Undo-Stapel hinzu, unter Beachtung der maximalen Historiengröße.
     *
     * @param command Der Befehl
     */
    private void pushToUndo(Command command) {
        if (undoStack.size() >= maxHistorySize) {
            undoStack.removeLast();
        }
        undoStack.push(command);
    }


    /**
     * Fügt einen Befehl zum Redo-Stapel hinzu, unter Beachtung der maximalen Historiengröße.
     *
     * @param command Der Befehl
     */
    private void pushToRedo(Command command) {
        if (redoStack.size() >= maxHistorySize) {
            redoStack.removeLast();
        }
        redoStack.push(command);
    }


    /**
     * Gibt die Anzahl der verfügbaren Undo-Schritte zurück.
     *
     * @return Anzahl der Undo-Befehle
     */
    public synchronized int getUndoCount() {
        return undoStack.size();
    }


    /**
     * Gibt die Anzahl der verfügbaren Redo-Schritte zurück.
     *
     * @return Anzahl der Redo-Befehle
     */
    public synchronized int getRedoCount() {
        return redoStack.size();
    }


    /**
     * Löscht Undo- und Redo-Stapel vollständig.
     */
    public void clearAll() {
        undoStack.clear();
        redoStack.clear();
    }


    /**
     * Startet eine neue zusammengesetzte Befehlsausführung (CompositeCommand).
     * Es darf nur eine gleichzeitig aktiv sein.
     *
     * @throws IllegalStateException wenn bereits ein Composite aktiv ist
     */
    public synchronized void beginComposite() {
        if (currentComposite != null)
            throw new IllegalStateException("Composite already started");

        currentComposite = new CompositeCommand();
    }


    /**
     * Beendet die aktive zusammengesetzte Befehlsausführung und speichert sie.
     *
     * @throws IllegalStateException wenn kein aktives Composite existiert
     */
    public synchronized void endComposite() {
        if (currentComposite == null)
            throw new IllegalStateException("No composite to end");

        if (!currentComposite.isEmpty()) {
            pushToUndo(currentComposite);
        }
        currentComposite = null;
    }
}
