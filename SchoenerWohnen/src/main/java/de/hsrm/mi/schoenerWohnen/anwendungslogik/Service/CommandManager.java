package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;


/**
 * Manages execution of commands and supports undo/redo functionality.
 */
public class CommandManager {
    private Deque<Command> undoStack;
    private Deque<Command> redoStack;
    private final int maxHistorySize;

    /**
     * Creates a CommandManager with a given history size limit.
     *
     * @param maxHistorySize maximum number of commands to keep in undo/redo history
     */
    public CommandManager(int maxHistorySize) {
        this.maxHistorySize = Math.max(1, maxHistorySize);
        this.undoStack = new ArrayDeque<>(this.maxHistorySize);
        this.redoStack = new ArrayDeque<>(this.maxHistorySize);
        System.out.println(String.format("Initialized CommandManager with history size %d", this.maxHistorySize));
        undoStack = new ArrayDeque<>();
        redoStack = new ArrayDeque<>();
    }

    public void execute(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    /**
     * Default constructor with a history limit of 100 commands.
     */
    /**
     * Executes the given command, adds it to the undo history, and clears the redo history.
     *
     * @param command Command to execute
     * @throws NullPointerException if command is null
     */
    public synchronized void executeCommand(Command command) {
        Objects.requireNonNull(command, "Command cannot be null");
        try {
            command.execute();
            pushToUndo(command);
            redoStack.clear();
            System.out.println(String.format("Executed command %s", command.getClass().getSimpleName()));
        } catch (Exception e) {
            System.out.println(String.format("Error executing command %s, %s, %s", command.getClass().getSimpleName(), e.getMessage(), e));
            throw e;
        }
    }

    /**
     * Undoes the most recently executed command.
     *
     * @return true if a command was undone, false if there was nothing to undo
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
            System.out.println(String.format("Error undoing command %s: %s", command.getClass().getSimpleName(), e.getMessage(), e));
            // If undo fails, we do not re-add to redoStack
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

    /**
     * Clears both undo and redo histories.
     */
    public synchronized void clearHistory() {
        undoStack.clear();
        redoStack.clear();
        System.out.println("Cleared command history");
    }

    private void pushToUndo(Command command) {
        if (undoStack.size() >= maxHistorySize) {
            // Remove the oldest command to maintain size limit
            undoStack.removeLast();
        }
        undoStack.push(command);
    }

    private void pushToRedo(Command command) {
        if (redoStack.size() >= maxHistorySize) {
            // Remove the oldest command to maintain size limit
            redoStack.removeLast();
        }
        redoStack.push(command);
    }

    /**
     * Returns number of commands currently in undo history.
     */
    public synchronized int getUndoCount() {
        return undoStack.size();
    }

    /**
     * Returns number of commands currently in redo history.
     */
    public synchronized int getRedoCount() {
        return redoStack.size();
    }

    public void clearAll() {
       undoStack.clear();
        redoStack.clear();
    }
}
