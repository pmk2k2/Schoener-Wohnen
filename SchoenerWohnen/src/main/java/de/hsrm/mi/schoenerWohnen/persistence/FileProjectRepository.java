package de.hsrm.mi.schoenerWohnen.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class FileProjectRepository implements ProjectRepository {

    private final Gson gson;

    public FileProjectRepository() {
        gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    @Override
    public void save(Project project, Path path) {
        try {
            Files.createDirectories(path.getParent());
            try (FileWriter writer = new FileWriter(path.toFile())) {
                gson.toJson(project, writer);
                System.out.println("Projekt gespeichert unter: " + path.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("Fehler beim Speichern: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Project> load(Path path) {
        try (FileReader reader = new FileReader(path.toFile())) {
            Project project = gson.fromJson(reader, Project.class);
            System.out.println("Projekt geladen: " + project.getName());
            return Optional.of(project);
        } catch (IOException e) {
            System.err.println("Fehler beim Laden: " + e.getMessage());
            return Optional.empty();
        }
    }
}
