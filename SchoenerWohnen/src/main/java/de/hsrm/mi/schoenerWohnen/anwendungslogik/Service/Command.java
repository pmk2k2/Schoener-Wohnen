package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

public interface Command {
    void execute();

    void undo();

    void redo();
}
