package paint.model.decorator;

import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import paint.model.Shape;

/**
 * Decorator that adds a colored border around a shape
 */
public class BorderDecorator extends ShapeDecorator {
    
    private double borderWidth;
    private Color borderColor;
    private double padding;
    
    /**
     * Constructor with default border settings
     */
    public BorderDecorator(Shape decoratedShape) {
        this(decoratedShape, 3.0, Color.BLACK, 5.0);
    }
    
    /**
     * Constructor with custom border settings
     */
    public BorderDecorator(Shape decoratedShape, double borderWidth, 
                          Color borderColor, double padding) {
        super(decoratedShape);
        this.borderWidth = borderWidth;
        this.borderColor = borderColor;
        this.padding = padding;
    }
    
    @Override
    public void draw(Canvas canvas) {
        // First draw the original shape
        decoratedShape.draw(canvas);
        
        // Then draw the border around it
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.save();
        
        // Set border style
        gc.setStroke(borderColor);
        gc.setLineWidth(borderWidth);
        
        // Calculate border rectangle
        Point2D topLeft = decoratedShape.getTopLeft();
        Point2D end = decoratedShape.getEndPosition();
        
        double minX = Math.min(topLeft.getX(), end.getX()) - padding;
        double minY = Math.min(topLeft.getY(), end.getY()) - padding;
        double maxX = Math.max(topLeft.getX(), end.getX()) + padding;
        double maxY = Math.max(topLeft.getY(), end.getY()) + padding;
        
        double width = maxX - minX;
        double height = maxY - minY;
        
        // Draw border rectangle
        gc.strokeRect(minX, minY, width, height);
        
        gc.restore();
    }
    
    @Override
    protected ShapeDecorator createDecoratorFor(Shape shape) {
        return new BorderDecorator(shape, borderWidth, borderColor, padding);
    }
    
    // Getters and setters
    public double getBorderWidth() { return borderWidth; }
    public void setBorderWidth(double borderWidth) { this.borderWidth = borderWidth; }
    
    public Color getBorderColor() { return borderColor; }
    public void setBorderColor(Color borderColor) { this.borderColor = borderColor; }
    
    public double getPadding() { return padding; }
    public void setPadding(double padding) { this.padding = padding; }
}
