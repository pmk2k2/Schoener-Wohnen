package de.hsrm.mi.schoenerWohnen.persistence;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Project;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.PlanObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.WallObject;
import de.hsrm.mi.schoenerWohnen.util.RuntimeTypeAdapterFactory;

public class FileProjectRepository implements ProjectRepository {

    private final Gson gson;

    public FileProjectRepository() {
        // Register polymorphic adapter for PlanObject
        RuntimeTypeAdapterFactory<PlanObject> planObjectAdapter = RuntimeTypeAdapterFactory.of(PlanObject.class, "type")
                .registerSubtype(FurnitureObject.class, "furniture")
                .registerSubtype(WallObject.class, "wall");

        this.gson = new GsonBuilder()
                .registerTypeAdapterFactory(planObjectAdapter)
                .registerTypeAdapter(Path.class, new JsonSerializer<Path>() {
                    @Override
                    public JsonElement serialize(Path src, java.lang.reflect.Type typeOfSrc,
                            JsonSerializationContext context) {
                        return new JsonPrimitive(src.toString());
                    }
                })
                .registerTypeAdapter(Path.class, new JsonDeserializer<Path>() {
                    @Override
                    public Path deserialize(JsonElement json, java.lang.reflect.Type typeOfT,
                            JsonDeserializationContext context)
                            throws JsonParseException {
                        return Paths.get(json.getAsString());
                    }
                })
                .setPrettyPrinting()
                .create();
    }

    @Override
    public void save(Project project, Path path) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = new FileWriter(path.toFile())) {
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
        try (Reader reader = new FileReader(path.toFile())) {
            Project project = gson.fromJson(reader, Project.class);
            System.out.println("Projekt geladen: " + project.getName());
            return Optional.of(project);
        } catch (IOException e) {
            System.err.println("Fehler beim Laden: " + e.getMessage());
            return Optional.empty();
        }
    }
}
