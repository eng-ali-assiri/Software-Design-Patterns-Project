package paint.model.decorator;

import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import paint.model.Shape;
import java.util.Map;

/**
 * Decorator Pattern - Abstract Decorator
 * 
 * Base class for all shape decorators. Decorators wrap a shape
 * and add additional behavior without modifying the original shape.
 */
public abstract class ShapeDecorator extends Shape {
    
    protected Shape decoratedShape;
    
    /**
     * Constructor that wraps a shape
     */
    public ShapeDecorator(Shape decoratedShape) {
        super();
        if (decoratedShape == null) {
            throw new IllegalArgumentException("Cannot decorate null shape");
        }
        this.decoratedShape = decoratedShape;
    }
    
    // ========== Delegate to wrapped shape ==========
    
    @Override
    public void setPosition(Point2D position) {
        decoratedShape.setPosition(position);
    }
    
    @Override
    public Point2D getPosition() {
        return decoratedShape.getPosition();
    }
    
    @Override
    public void setEndPosition(Point2D position) {
        decoratedShape.setEndPosition(position);
    }
    
    @Override
    public Point2D getEndPosition() {
        return decoratedShape.getEndPosition();
    }
    
    @Override
    public void setColor(Color color) {
        decoratedShape.setColor(color);
    }
    
    @Override
    public Color getColor() {
        return decoratedShape.getColor();
    }
    
    @Override
    public void setFillColor(Color color) {
        decoratedShape.setFillColor(color);
    }
    
    @Override
    public Color getFillColor() {
        return decoratedShape.getFillColor();
    }
    
    @Override
    public Point2D getTopLeft() {
        return decoratedShape.getTopLeft();
    }
    
    @Override
    public void setTopLeft(Point2D pos) {
        decoratedShape.setTopLeft(pos);
    }
    
    @Override
    public Map<String, Double> getProperties() {
        return decoratedShape.getProperties();
    }
    
    @Override
    public void setProperties(Map<String, Double> properties) {
        decoratedShape.setProperties(properties);
    }
    
    /**
     * Draw the decorated shape
     * Subclasses should override to add decoration
     */
    @Override
    public void draw(Canvas canvas) {
        decoratedShape.draw(canvas);
    }
    
    @Override
    public Shape cloneShape() throws CloneNotSupportedException {
        // Clone the decorated shape and wrap it with the same decorator
        Shape clonedShape = decoratedShape.cloneShape();
        return createDecoratorFor(clonedShape);
    }
    
    /**
     * Create a new instance of this decorator wrapping the given shape
     * Subclasses must implement this for proper cloning
     */
    protected abstract ShapeDecorator createDecoratorFor(Shape shape);
    
    /**
     * Get the wrapped shape
     */
    public Shape getDecoratedShape() {
        return decoratedShape;
    }
    
    /**
     * Unwrap all decorators and get the original shape
     */
    public Shape getBaseShape() {
        Shape current = decoratedShape;
        while (current instanceof ShapeDecorator) {
            current = ((ShapeDecorator) current).getDecoratedShape();
        }
        return current;
    }
}

