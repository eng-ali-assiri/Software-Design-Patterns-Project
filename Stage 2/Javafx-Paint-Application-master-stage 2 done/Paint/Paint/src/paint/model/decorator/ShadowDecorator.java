
package paint.model.decorator;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import paint.model.Shape;

/**
 * Decorator that adds a shadow effect to a shape
 */
public class ShadowDecorator extends ShapeDecorator {
    
    private double offsetX;
    private double offsetY;
    private double blurRadius;
    private Color shadowColor;
    
    /**
     * Constructor with default shadow settings
     */
    public ShadowDecorator(Shape decoratedShape) {
        this(decoratedShape, 5.0, 5.0, 10.0, Color.gray(0, 0.5));
    }
    
    /**
     * Constructor with custom shadow settings
     */
    public ShadowDecorator(Shape decoratedShape, double offsetX, double offsetY, 
                          double blurRadius, Color shadowColor) {
        super(decoratedShape);
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.blurRadius = blurRadius;
        this.shadowColor = shadowColor;
    }
    
    @Override
    public void draw(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        
        // Save current state
        gc.save();
        
        // Apply shadow effect
        DropShadow shadow = new DropShadow();
        shadow.setOffsetX(offsetX);
        shadow.setOffsetY(offsetY);
        shadow.setRadius(blurRadius);
        shadow.setColor(shadowColor);
        gc.setEffect(shadow);
        
        // Draw the decorated shape with shadow
        decoratedShape.draw(canvas);
        
        // Restore state (remove shadow effect)
        gc.restore();
    }
    
    @Override
    protected ShapeDecorator createDecoratorFor(Shape shape) {
        return new ShadowDecorator(shape, offsetX, offsetY, blurRadius, shadowColor);
    }
    
    // Getters and setters
    public double getOffsetX() { return offsetX; }
    public void setOffsetX(double offsetX) { this.offsetX = offsetX; }
    
    public double getOffsetY() { return offsetY; }
    public void setOffsetY(double offsetY) { this.offsetY = offsetY; }
    
    public double getBlurRadius() { return blurRadius; }
    public void setBlurRadius(double blurRadius) { this.blurRadius = blurRadius; }
    
    public Color getShadowColor() { return shadowColor; }
    public void setShadowColor(Color shadowColor) { this.shadowColor = shadowColor; }
}
