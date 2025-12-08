package paint.model.decorator;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.Glow;
import javafx.scene.paint.Color;
import paint.model.Shape;

/**
 * Decorator that adds a glow effect to a shape
 */
public class GlowDecorator extends ShapeDecorator {
    
    private double glowLevel; // 0.0 to 1.0
    
    /**
     * Constructor with default glow settings
     */
    public GlowDecorator(Shape decoratedShape) {
        this(decoratedShape, 0.7);
    }
    
    /**
     * Constructor with custom glow level
     */
    public GlowDecorator(Shape decoratedShape, double glowLevel) {
        super(decoratedShape);
        this.glowLevel = Math.max(0.0, Math.min(1.0, glowLevel));
    }
    
    @Override
    public void draw(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        // Save current state
        gc.save();
        
        // Apply glow effect
        Glow glow = new Glow();
        glow.setLevel(glowLevel);
        gc.setEffect(glow);
        
        // Draw the decorated shape with glow
        decoratedShape.draw(canvas);
        
        // Restore state
        gc.restore();
    }
    
    @Override
    protected ShapeDecorator createDecoratorFor(Shape shape) {
        return new GlowDecorator(shape, glowLevel);
    }
    
    // Getters and setters
    public double getGlowLevel() { return glowLevel; }
    public void setGlowLevel(double glowLevel) { 
        this.glowLevel = Math.max(0.0, Math.min(1.0, glowLevel));
    }
}