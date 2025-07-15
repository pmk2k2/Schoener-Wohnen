package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddFloorCommand;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands.AddRoomCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UndoRedoTest {

    private ProjectService projectService;

    @BeforeEach
    public void setup() {
        projectService = new ProjectService();
        projectService.createNewProject("UndoRedoTest");
    }

    @Test
    public void testUndoRedoFloor() {
        Floor floor = new Floor("Etage A");
        floor.setPosition(0, 0);
        floor.setSize(600, 400);

        projectService.execute(new AddFloorCommand(projectService, floor));
        assertEquals(1, projectService.getCurrentProject().getFloors().size(), "Floor should be added");

        projectService.undo();
        assertEquals(0, projectService.getCurrentProject().getFloors().size(), "Undo should remove the floor");

        projectService.redo();
        assertEquals(1, projectService.getCurrentProject().getFloors().size(), "Redo should re-add the floor");
    }
}
