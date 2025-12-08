package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Triangle;
import paint.model.Shape;
import java.util.HashMap;

public class TriangleFactory implements IShapeFactory {
    
    @Override
    public Shape createShape(Point2D start, Point2D end, Color color) {
        return new Triangle(start, end, color);
    }
    
    @Override
    public Shape createShape(HashMap<String, Double> properties) {
        Triangle triangle = new Triangle();
        triangle.setProperties(properties);
        return triangle;
    }
}


