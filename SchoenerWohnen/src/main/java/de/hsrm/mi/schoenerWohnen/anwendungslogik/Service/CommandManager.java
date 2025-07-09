package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manages execution of commands and supports undo/redo functionality.
 */
public class CommandManager {
    private static final Logger logger = LoggerFactory.getLogger(CommandManager.class);
    private final Deque<Command> undoStack;
    private final Deque<Command> redoStack;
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
        logger.info("Initialized CommandManager with history size {}", this.maxHistorySize);
    }

    /**
     * Default constructor with a history limit of 100 commands.
     */
    public CommandManager() {
        this(100);
    }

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
            logger.debug("Executed command {}", command.getClass().getSimpleName());
        } catch (Exception e) {
            logger.error("Error executing command {}: {}", command.getClass().getSimpleName(), e.getMessage(), e);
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
            logger.debug("Nothing to undo");
            return false;
        }
        Command command = undoStack.pop();
        try {
            command.undo();
            pushToRedo(command);
            logger.debug("Undid command {}", command.getClass().getSimpleName());
            return true;
        } catch (Exception e) {
            logger.error("Error undoing command {}: {}", command.getClass().getSimpleName(), e.getMessage(), e);
            // If undo fails, we do not re-add to redoStack
            return false;
        }
    }

    /**
     * Redoes the most recently undone command.
     *
     * @return true if a command was redone, false if there was nothing to redo
     */
    public synchronized boolean redo() {
        if (redoStack.isEmpty()) {
            logger.debug("Nothing to redo");
            return false;
        }
        Command command = redoStack.pop();
        try {
            command.execute();
            pushToUndo(command);
            logger.debug("Redid command {}", command.getClass().getSimpleName());
            return true;
        } catch (Exception e) {
            logger.error("Error redoing command {}: {}", command.getClass().getSimpleName(), e.getMessage(), e);
            // If redo fails, we do not re-add to undoStack
            return false;
        }
    }

    /**
     * Clears both undo and redo histories.
     */
    public synchronized void clearHistory() {
        undoStack.clear();
        redoStack.clear();
        logger.info("Cleared command history");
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
