package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Shape;
import java.util.HashMap;

/**
 * Factory Method Pattern - Abstract Factory Interface
 * Each concrete shape will have its own factory implementation
 */
public interface IShapeFactory {
    /**
     * Create shape with drawing parameters
     */
    Shape createShape(Point2D start, Point2D end, Color color);
    
    /**
     * Create shape from saved properties (for loading from XML/JSON)
     */
    Shape createShape(HashMap<String, Double> properties);
}


