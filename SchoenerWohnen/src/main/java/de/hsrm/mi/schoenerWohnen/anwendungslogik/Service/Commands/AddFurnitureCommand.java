package de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Commands;

import de.hsrm.mi.schoenerWohnen.anwendungslogik.Model.FurnitureObject;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.Command;
import de.hsrm.mi.schoenerWohnen.anwendungslogik.Service.ProjectService;

public class AddFurnitureCommand implements Command {
  private final ProjectService service;
  private final FurnitureObject furn;
  public AddFurnitureCommand(ProjectService s, FurnitureObject f) {
    service = s; furn = f;
  }

  @Override
  public void execute() {
  }

  @Override
  public void undo() {
    service.getCurrentProject().getPlanObjects().remove(furn);
  }
  
  @Override
  public void redo() {
    service.getCurrentProject().getPlanObjects().add(furn);
  }
}
