package paint.controller.command;

import paint.model.Shape;
import paint.controller.DrawingEngineManager;

public class AddShapeCommand implements Command {
    
    private final DrawingEngineManager manager;
    private final Shape shape;
    private boolean executed;
    
    public AddShapeCommand(DrawingEngineManager manager, Shape shape) {
        if (manager == null) {
            throw new IllegalArgumentException("DrawingEngineManager cannot be null");
        }
        if (shape == null) {
            throw new IllegalArgumentException("Shape cannot be null");
        }
        
        this.manager = manager;
        this.shape = shape;
        this.executed = false;
    }
    
    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Command has already been executed");
        }
        
        manager.addShapeDirectly(shape);
        executed = true;
        
        System.out.println("AddShapeCommand executed: " + getDescription());
    }
    
    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command has not been executed yet");
        }
        
        manager.removeShapeDirectly(shape);
        executed = false;
        
        System.out.println("AddShapeCommand undone: " + getDescription());
    }
    
    @Override
    public String getDescription() {
        String shapeName = shape.getClass().getSimpleName();
        int x = (int) shape.getTopLeft().getX();
        int y = (int) shape.getTopLeft().getY();
        
        return String.format("Add %s at (%d, %d)", shapeName, x, y);
    }
    
    @Override
    public boolean canExecute() {
        return !executed && !manager.getShapes().contains(shape);
    }
    
    @Override
    public boolean canUndo() {
        return executed;
    }
    
    public Shape getShape() {
        return shape;
    }
    
    public boolean isExecuted() {
        return executed;
    }
}