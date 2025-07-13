package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import java.util.Objects;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.Floor;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class AddFurnitureCommand implements Command {
  private final ProjectService service;
  private final FurnitureObject furn;
  private final Floor targetFloor;

  public AddFurnitureCommand(ProjectService s, FurnitureObject f, Floor floor) {
    this.service = Objects.requireNonNull(s);
    this.furn = Objects.requireNonNull(f);
    this.targetFloor = Objects.requireNonNull(floor);
  }

  @Override
  public void execute() {
    targetFloor.addFurniture(furn);
  }

  @Override
  public void undo() {
    targetFloor.removeFurniture(furn);
  }

  @Override
  public void redo() {
    targetFloor.addFurniture(furn);
  }
}
