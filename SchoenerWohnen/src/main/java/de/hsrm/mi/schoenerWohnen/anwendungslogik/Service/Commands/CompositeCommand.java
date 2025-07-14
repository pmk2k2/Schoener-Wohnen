package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;

public class CompositeCommand implements Command {
    private final List<Command> commands = new ArrayList<>();

    public void add(Command cmd) {
        commands.add(cmd);
    }

    public boolean isEmpty() {
        return commands.isEmpty();
    }

    @Override
    public void execute() {
        for (Command cmd : commands) {
            cmd.execute();
        }
    }

    @Override
    public void undo() {
        ListIterator<Command> it = commands.listIterator(commands.size());
        while (it.hasPrevious()) {
            it.previous().undo();
        }
    }

    @Override
    public void redo() {
        for (Command cmd : commands) {
            cmd.redo();
        }
    }
}