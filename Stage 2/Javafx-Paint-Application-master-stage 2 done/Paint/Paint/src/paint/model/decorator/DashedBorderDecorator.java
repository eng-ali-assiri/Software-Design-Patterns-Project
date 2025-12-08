package paint.model.decorator;

import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import paint.model.Shape;

/**
 * Decorator that adds a dashed border around a shape
 */
public class DashedBorderDecorator extends ShapeDecorator {
    
    private double borderWidth;
    private Color borderColor;
    private double padding;
    private double[] dashPattern;
    
    /**
     * Constructor with default dashed border settings
     */
    public DashedBorderDecorator(Shape decoratedShape) {
        this(decoratedShape, 2.0, Color.BLUE, 5.0, new double[]{10, 5});
    }
    
    /**
     * Constructor with custom dashed border settings
     */
    public DashedBorderDecorator(Shape decoratedShape, double borderWidth, 
                                Color borderColor, double padding, double[] dashPattern) {
        super(decoratedShape);
        this.borderWidth = borderWidth;
        this.borderColor = borderColor;
        this.padding = padding;
        this.dashPattern = dashPattern;
    }
    
    @Override
    public void draw(Canvas canvas) {
        // First draw the original shape
        decoratedShape.draw(canvas);
        
        // Then draw the dashed border
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.save();
        
        // Set dashed border style
        gc.setStroke(borderColor);
        gc.setLineWidth(borderWidth);
        gc.setLineDashes(dashPattern);
        
        // Calculate border rectangle
        Point2D topLeft = decoratedShape.getTopLeft();
        Point2D end = decoratedShape.getEndPosition();
        
        double minX = Math.min(topLeft.getX(), end.getX()) - padding;
        double minY = Math.min(topLeft.getY(), end.getY()) - padding;
        double maxX = Math.max(topLeft.getX(), end.getX()) + padding;
        double maxY = Math.max(topLeft.getY(), end.getY()) + padding;
        
        double width = maxX - minX;
        double height = maxY - minY;
        
        // Draw dashed border rectangle
        gc.strokeRect(minX, minY, width, height);
        
        gc.restore();
    }
    
    @Override
    protected ShapeDecorator createDecoratorFor(Shape shape) {
        return new DashedBorderDecorator(shape, borderWidth, borderColor, padding, dashPattern);
    }
    
    // Getters and setters
    public double getBorderWidth() { return borderWidth; }
    public void setBorderWidth(double borderWidth) { this.borderWidth = borderWidth; }
    
    public Color getBorderColor() { return borderColor; }
    public void setBorderColor(Color borderColor) { this.borderColor = borderColor; }
    
    public double getPadding() { return padding; }
    public void setPadding(double padding) { this.padding = padding; }
    
    public double[] getDashPattern() { return dashPattern; }
    public void setDashPattern(double[] dashPattern) { this.dashPattern = dashPattern; }
}

