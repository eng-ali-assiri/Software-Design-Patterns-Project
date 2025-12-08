package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Line;
import paint.model.Shape;
import java.util.HashMap;

public class LineFactory implements IShapeFactory {
    
    @Override
    public Shape createShape(Point2D start, Point2D end, Color color) {
        return new Line(start, end, color);
    }
    
    @Override
    public Shape createShape(HashMap<String, Double> properties) {
        Line line = new Line();
        line.setProperties(properties);
        return line;
    }
}


