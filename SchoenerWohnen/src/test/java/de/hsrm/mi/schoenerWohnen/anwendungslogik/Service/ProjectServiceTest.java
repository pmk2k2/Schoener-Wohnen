package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Coordinate;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Room;

public class ProjectServiceTest {

    private ProjectService projectService;

    @BeforeEach
    public void setup() {
        projectService = new ProjectService();
        projectService.createNewProject("TestProjekt");
    }

    @Test
    public void testAddFloor() {
        Floor floor = new Floor("Etage 1");
        floor.setPosition(100, 100);
        floor.setSize(800, 600);
        projectService.commitFloor(floor);

        List<Floor> floors = projectService.getCurrentProject().getFloors();
        assertEquals(1, floors.size());
        assertEquals("Etage 1", floors.get(0).getName());
    }

    @Test
    public void testAddRoomToFloor() {
        Floor floor = new Floor("Etage 1");
        floor.setPosition(0, 0);
        floor.setSize(1000, 1000);
        projectService.commitFloor(floor);

        Room room = new Room(new Coordinate(100, 100), 300, 200);
        assertTrue(projectService.validateNewRoom(room, floor).isEmpty());

        projectService.commitRoom(room, floor);

        assertTrue(floor.getRooms().contains(room));
        assertTrue(projectService.getCurrentProject().getFloors().get(0).getRooms().contains(room));
    }

    @Test
    public void testRoomValidationFailsOutsideFloor() {
        Floor floor = new Floor("Etage 1");
        floor.setPosition(0, 0);
        floor.setSize(500, 500);
        projectService.commitFloor(floor);

        // This room is partially outside the floor
        Room room = new Room(new Coordinate(450, 450), 100, 100);
        List<?> violations = projectService.validateNewRoom(room, floor);
        assertFalse(violations.isEmpty());
    }
}
