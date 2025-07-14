package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.CompositeCommand;

public class CommandManager {
    private Deque<Command> undoStack;
    private Deque<Command> redoStack;
    private final int maxHistorySize;
    private CompositeCommand currentComposite = null;


    public CommandManager(int maxHistorySize) {
        this.maxHistorySize = Math.max(1, maxHistorySize);
        System.out.println(String.format("Initialized CommandManager with history size %d", this.maxHistorySize));
        this.undoStack = new ArrayDeque<>();
        this.redoStack = new ArrayDeque<>();
    }

    public synchronized void executeCommand(Command command) {
        Objects.requireNonNull(command, "Command cannot be null");
        try {
            command.execute();

            if (currentComposite != null) {
                currentComposite.add(command);        // ➜ zur Gruppe hinzufügen
            } else {
                pushToUndo(command);                 // ➜ einzeln behandeln
            }

            redoStack.clear();
            System.out.println(String.format("Executed command %s", command.getClass().getSimpleName()));
        } catch (Exception e) {
            System.out.println(String.format("Error executing command %s, %s, %s", command.getClass().getSimpleName(),
                    e.getMessage(), e));
            throw e;
        }
    }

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

    public synchronized void clearHistory() {
        undoStack.clear();
        redoStack.clear();
        System.out.println("Cleared command history");
    }

    private void pushToUndo(Command command) {
        if (undoStack.size() >= maxHistorySize) {
            undoStack.removeLast();
        }
        undoStack.push(command);
    }

    private void pushToRedo(Command command) {
        if (redoStack.size() >= maxHistorySize) {
            redoStack.removeLast();
        }
        redoStack.push(command);
    }

    public synchronized int getUndoCount() {
        return undoStack.size();
    }

    public synchronized int getRedoCount() {
        return redoStack.size();
    }

    public void clearAll() {
        undoStack.clear();
        redoStack.clear();
    }

    public synchronized void beginComposite() {
        if (currentComposite != null)
            throw new IllegalStateException("Composite already started");

        currentComposite = new CompositeCommand();
    }

    public synchronized void endComposite() {
        if (currentComposite == null)
            throw new IllegalStateException("No composite to end");

        if (!currentComposite.isEmpty()) {
            pushToUndo(currentComposite);
        }
        currentComposite = null;
    }
}
