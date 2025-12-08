package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Rectangle;
import paint.model.Shape;
import java.util.HashMap;

public class RectangleFactory implements IShapeFactory {
    
    @Override
    public Shape createShape(Point2D start, Point2D end, Color color) {
        return new Rectangle(start, end, color);
    }
    
    @Override
    public Shape createShape(HashMap<String, Double> properties) {
        Rectangle rectangle = new Rectangle();
        rectangle.setProperties(properties);
        return rectangle;
    }
}


