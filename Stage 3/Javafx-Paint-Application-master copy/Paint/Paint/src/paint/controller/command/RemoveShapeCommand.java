package paint.controller.command;

import paint.model.Shape;
import paint.controller.DrawingEngineManager;

public class RemoveShapeCommand implements Command {
    
    private final DrawingEngineManager manager;
    private final Shape shape;
    private int originalIndex;
    private boolean executed;
    
    public RemoveShapeCommand(DrawingEngineManager manager, Shape shape) {
        if (manager == null) {
            throw new IllegalArgumentException("DrawingEngineManager cannot be null");
        }
        if (shape == null) {
            throw new IllegalArgumentException("Shape cannot be null");
        }
        
        this.manager = manager;
        this.shape = shape;
        this.executed = false;
        
        this.originalIndex = manager.getShapes().indexOf(shape);
        
        if (this.originalIndex == -1) {
            throw new IllegalArgumentException("Shape is not in the manager's list");
        }
    }
    
    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Command has already been executed");
        }
        
        manager.removeShapeDirectly(shape);
        executed = true;
        
        System.out.println("RemoveShapeCommand executed: " + getDescription());
    }
    
    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command has not been executed yet");
        }
        
        manager.addShapeAt(shape, originalIndex);
        executed = false;
        
        System.out.println("RemoveShapeCommand undone: " + getDescription());
    }
    
    @Override
    public String getDescription() {
        String shapeName = shape.getClass().getSimpleName();
        int x = (int) shape.getTopLeft().getX();
        int y = (int) shape.getTopLeft().getY();
        
        return String.format("Remove %s from (%d, %d)", shapeName, x, y);
    }
    
    @Override
    public boolean canExecute() {
        return !executed && manager.getShapes().contains(shape);
    }
    
    @Override
    public boolean canUndo() {
        return executed;
    }
}