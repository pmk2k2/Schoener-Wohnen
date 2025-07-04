package de.hsrm.mi.schoenerWohnen.anwendungslogik.Model;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Validation.RuleViolation;

public class Project {
    private long id;
    private String name;
    private final List<Floor> floors;
    private transient Path filePath;

    public Project(String name) {
        this.id = System.currentTimeMillis();
        this.name = name;
        this.floors = new ArrayList<>();
    }

    public void addFloor(Floor floor) {
        floors.add(floor);
    }

    public void removeFloor(Floor floor) {
        floors.remove(floor);
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public List<RuleViolation> validate() {
        return new ArrayList<>();
    }

    double calculateArea() {
        return 0;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Path getFilePath() {
        return filePath;
    }

    public void setFilePath(Path filePath) {
        this.filePath = filePath;
    }

    public void setName(String name) {
        this.name = name;
    }

}