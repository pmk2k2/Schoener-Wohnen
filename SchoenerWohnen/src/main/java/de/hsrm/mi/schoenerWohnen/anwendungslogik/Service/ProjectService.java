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
    }

    public void setCommandManager(CommandManager manager) {
        this.cmdMgr = manager;
    }

    public CommandManager getCommandManager() {
        return this.cmdMgr;
    }

    public void createNewProject(String name) {
        this.currentProject = new Project(name);
        if (cmdMgr != null) {
            cmdMgr.clearAll();
        }
    }

    public Project getCurrentProject() {
        return this.currentProject;
    }

    public void setCurrentProject(Project p) {
        this.currentProject = p;
    }

    public void save() {
        if (currentProject != null) {
            Path path = Path.of("saves", currentProject.getName() + ".json");
            repo.save(currentProject, path);
            System.out.println("save");
        } else
            System.out.println("current project =0");
    }

    public void load(String pathString) {
        Optional<Project> result = repo.load(Path.of(pathString));
        result.ifPresent(p -> this.currentProject = p);
    }

    // save
    // export
    // validate
    // execute

}
