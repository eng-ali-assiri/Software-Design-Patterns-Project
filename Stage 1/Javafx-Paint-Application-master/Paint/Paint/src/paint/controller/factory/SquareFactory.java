package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Square;
import paint.model.Shape;
import java.util.HashMap;

public class SquareFactory implements IShapeFactory {
    
    @Override
    public Shape createShape(Point2D start, Point2D end, Color color) {
        return new Square(start, end, color);
    }
    
    @Override
    public Shape createShape(HashMap<String, Double> properties) {
        Square square = new Square();
        square.setProperties(properties);
        return square;
    }
}

