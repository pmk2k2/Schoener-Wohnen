package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.nio.file.Path;
import java.util.Optional;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleEngine;
import de.hsrm.mi.schoenerWohnen.persistence.FileProjectRepository;
import de.hsrm.mi.schoenerWohnen.persistence.ProjectRepository;

public class ProjectService {

    private final ProjectRepository repo;
    private final RuleEngine ruleEngine;
    private CommandManager cmdMgr;
    private Project currentProject;

    public ProjectService() {
        this.repo = new FileProjectRepository();
        this.ruleEngine = new RuleEngine();
        this.cmdMgr = new CommandManager();
    }

    public void setCommandManager(CommandManager manager) {
        this.cmdMgr = manager;
    }

    public CommandManager getCommandManager() {
        return cmdMgr;
    }

    public void createNewProject(String name) {
        this.currentProject = new Project(name);
        this.cmdMgr = new CommandManager();
    }

    public Project getCurrentProject() {
        return this.currentProject;
    }

    public void setCurrentProject(Project p) {
        this.currentProject = p;
    }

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

    public void saveToPath(Path path) {
        if (currentProject != null) {
            currentProject.setFilePath(path);
            repo.save(currentProject, path);
            System.out.println("Projekt gespeichert unter: " + path.toAbsolutePath());
        } else {
            System.out.println("currentProject=0");
        }
    }

    public void load(String pathString) {
        Optional<Project> result = repo.load(Path.of(pathString));
        result.ifPresent(p -> this.currentProject = p);
    }

    public void execute(Command command) {
        if (cmdMgr != null) {
            cmdMgr.execute(command);
        } else {
            System.err.println("CommandManager=null");
        }
    }

    // export
    // validate
    // execute

}
