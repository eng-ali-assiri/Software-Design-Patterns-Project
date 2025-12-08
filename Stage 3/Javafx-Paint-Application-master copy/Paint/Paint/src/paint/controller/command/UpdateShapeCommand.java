package paint.controller.command;

import paint.model.Shape;
import paint.controller.DrawingEngineManager;

public class UpdateShapeCommand implements Command {
    
    private final DrawingEngineManager manager;
    private final Shape oldShape;
    private final Shape newShape;
    private int originalIndex;
    private boolean executed;
    
    public UpdateShapeCommand(DrawingEngineManager manager, Shape oldShape, Shape newShape) {
        if (manager == null) {
            throw new IllegalArgumentException("DrawingEngineManager cannot be null");
        }
        if (oldShape == null || newShape == null) {
            throw new IllegalArgumentException("Shapes cannot be null");
        }
        if (oldShape == newShape) {
            throw new IllegalArgumentException("Old and new shapes are the same object");
        }
        
        this.manager = manager;
        this.oldShape = oldShape;
        this.newShape = newShape;
        this.executed = false;
        
        this.originalIndex = manager.getShapes().indexOf(oldShape);
        
        if (this.originalIndex == -1) {
            throw new IllegalArgumentException("Old shape is not in the manager's list");
        }
    }
    
    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Command has already been executed");
        }
        
        manager.updateShapeDirectly(oldShape, newShape);
        executed = true;
        
        System.out.println("UpdateShapeCommand executed: " + getDescription());
    }
    
    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command has not been executed yet");
        }
        
        manager.updateShapeDirectly(newShape, oldShape);
        executed = false;
        
        System.out.println("UpdateShapeCommand undone: " + getDescription());
    }
    
    @Override
    public String getDescription() {
        String shapeName = oldShape.getClass().getSimpleName();
        return String.format("Update %s", shapeName);
    }
    
    @Override
    public boolean canExecute() {
        return !executed && manager.getShapes().contains(oldShape);
    }
    
    @Override
    public boolean canUndo() {
        return executed;
    }
}