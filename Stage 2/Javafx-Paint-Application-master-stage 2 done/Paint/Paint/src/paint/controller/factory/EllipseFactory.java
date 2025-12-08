package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Ellipse;
import paint.model.Shape;
import java.util.HashMap;

public class EllipseFactory implements IShapeFactory {
    
    @Override
    public Shape createShape(Point2D start, Point2D end, Color color) {
        return new Ellipse(start, end, color);
    }
    
    @Override
    public Shape createShape(HashMap<String, Double> properties) {
        Ellipse ellipse = new Ellipse();
        ellipse.setProperties(properties);
        return ellipse;
    }
}


