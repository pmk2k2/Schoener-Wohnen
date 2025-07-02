package de.hsrm.mi.schoenerWohnen.persistence;

import java.nio.file.Path;
import java.util.Optional;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;

public interface ProjectRepository {
    void save(Project project);

    Optional<Project> load(Path path);
}
