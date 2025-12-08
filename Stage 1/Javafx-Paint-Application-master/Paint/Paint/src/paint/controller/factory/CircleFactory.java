package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Circle;
import paint.model.Shape;
import java.util.HashMap;

public class CircleFactory implements IShapeFactory {
    
    @Override
    public Shape createShape(Point2D start, Point2D end, Color color) {
        return new Circle(start, end, color);
    }
    
    @Override
    public Shape createShape(HashMap<String, Double> properties) {
        Circle circle = new Circle();
        circle.setProperties(properties);
        return circle;
    }
}


