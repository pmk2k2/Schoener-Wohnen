package de.hsrm.mi.schoenerWohnen.persistence;

import java.io.*;
import java.nio.file.Path;
import java.util.Optional;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;

public class FileProjectRepository implements ProjectRepository {

    private static final String SAVE_DIR = "saves";

    @Override
    public void save(Project project) {
        try {
            File dir = new File(SAVE_DIR);
            if (!dir.exists())
                dir.mkdirs();

            Path filePath = Path.of(SAVE_DIR, project.getName() + ".ser");

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                oos.writeObject(project);
            }

            System.out.println("Projekt gespeichert unter: " + filePath);

        } catch (IOException e) {
            System.err.println("Fehler beim Speichern: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public Optional<Project> load(Path path) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path.toFile()))) {
            Object obj = ois.readObject();
            if (obj instanceof Project project) {
                System.out.println("Projekt geladen: " + project.getName());
                return Optional.of(project);
            } else {
                System.err.println("Datei enthält kein gültiges Project-Objekt.");
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Fehler beim Laden: " + e.getMessage());
        }
        return Optional.empty();
    }
}
