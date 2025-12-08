package paint.controller.command;

import paint.model.Shape;
import javafx.scene.paint.Color;

public class ChangeColorCommand implements Command {
    
    private final Shape shape;
    private final Color oldColor;
    private final Color newColor;
    private boolean executed;
    
    public ChangeColorCommand(Shape shape, Color oldColor, Color newColor) {
        if (shape == null) {
            throw new IllegalArgumentException("Shape cannot be null");
        }
        if (oldColor == null || newColor == null) {
            throw new IllegalArgumentException("Colors cannot be null");
        }
        if (oldColor.equals(newColor)) {
            throw new IllegalArgumentException("Old and new colors are the same");
        }
        
        this.shape = shape;
        this.oldColor = oldColor;
        this.newColor = newColor;
        this.executed = false;
    }
    
    @Override
    public void execute() {
        if (executed) {
            throw new IllegalStateException("Command has already been executed");
        }
        
        shape.setFillColor(newColor);
        executed = true;
        
        System.out.println("ChangeColorCommand executed: " + getDescription());
    }
    
    @Override
    public void undo() {
        if (!executed) {
            throw new IllegalStateException("Command has not been executed yet");
        }
        
        shape.setFillColor(oldColor);
        executed = false;
        
        System.out.println("ChangeColorCommand undone: " + getDescription());
    }
    
    @Override
    public String getDescription() {
        String shapeName = shape.getClass().getSimpleName();
        return String.format("Change %s color", shapeName);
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