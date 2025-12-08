package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Shape;
import paint.model.ShapeGroup;
import java.util.HashMap;

/**
 * Factory for creating ShapeGroup (Composite Pattern)
 */
public class ShapeGroupFactory implements IShapeFactory {
    
    @Override
    public Shape createShape(Point2D start, Point2D end, Color color) {
        return new ShapeGroup(start, end, color);
    }
    
    @Override
    public Shape createShape(HashMap<String, Double> properties) {
        ShapeGroup group = new ShapeGroup();
        group.setProperties(properties);
        return group;
    }
}

