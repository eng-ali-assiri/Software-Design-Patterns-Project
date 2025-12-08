package paint.controller.command;

import paint.model.Shape;
import javafx.geometry.Point2D;

public class MoveShapeCommand implements Command {
    
    private final Shape shape;
    private final Point2D oldPosition;
    private final Point2D newPosition;
    private boolean executed;
    
    public MoveShapeCommand(Shape shape, Point2D oldPosition, Point2D newPosition) {
        if (shape == null) {
            throw new IllegalArgumentException("Shape cannot be null");
        }
        if (oldPosition == null || newPosition == null) {
            throw new IllegalArgumentException("Positions cannot be null");
        }
        if (oldPosition.equals(newPosition)) {
            throw new IllegalArgumentException("Old and new positions are the same");
        }
        
        this.shape = shape;
        this.oldPosition = oldPosition;
        this.newPosition = newPosition;
        this.executed = false;
    }
    
    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Command has already been executed");
        }
        
        shape.setTopLeft(newPosition);
        executed = true;
        
        System.out.println("MoveShapeCommand executed: " + getDescription());
    }
    
    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command has not been executed yet");
        }
        
        shape.setTopLeft(oldPosition);
        executed = false;
        
        System.out.println("MoveShapeCommand undone: " + getDescription());
    }
    
    @Override
    public String getDescription() {
        String shapeName = shape.getClass().getSimpleName();
        int oldX = (int) oldPosition.getX();
        int oldY = (int) oldPosition.getY();
        int newX = (int) newPosition.getX();
        int newY = (int) newPosition.getY();
        
        return String.format("Move %s from (%d, %d) to (%d, %d)", 
                           shapeName, oldX, oldY, newX, newY);
    }
    
    @Override
    public boolean canExecute() {
        return !executed;
    }
    
    @Override
    public boolean canUndo() {
        return executed;
    }
}