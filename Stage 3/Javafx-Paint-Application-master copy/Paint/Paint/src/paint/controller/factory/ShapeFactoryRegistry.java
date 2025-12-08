package paint.controller.factory;

import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import paint.model.Shape;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Factory Method Pattern - Registry Implementation
 * Central registry for all shape factories
 * Allows dynamic registration of new shape types
 */
public class ShapeFactoryRegistry {
    
    // Registry of all available shape factories
    private static final Map<String, IShapeFactory> factories = new HashMap<>();
    
    // Static initialization - register all default shapes
    static {
        registerDefaultFactories();
    }
    
    /**
     * Register all built-in shape factories
     */
    private static void registerDefaultFactories() {
        factories.put("Circle", new CircleFactory());
        factories.put("Ellipse", new EllipseFactory());
        factories.put("Rectangle", new RectangleFactory());
        factories.put("Square", new SquareFactory());
        factories.put("Line", new LineFactory());
        factories.put("Triangle", new TriangleFactory());
        // NEW: Register ShapeGroup factory for Composite Pattern
        factories.put("ShapeGroup", new ShapeGroupFactory());
    }
    
    /**
     * Create shape with drawing parameters
     * 
     * @param type The shape type (e.g., "Circle", "Rectangle")
     * @param start Starting point
     * @param end Ending point
     * @param color Shape color
     * @return Created shape instance
     * @throws IllegalArgumentException if shape type is not supported
     */
    public static Shape createShape(String type, Point2D start, Point2D end, Color color) {
        IShapeFactory factory = factories.get(type);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown shape type: " + type);
        }
        return factory.createShape(start, end, color);
    }
    
    /**
     * Create shape from properties (for loading from files)
     * 
     * @param type The shape type
     * @param properties Shape properties map
     * @return Created shape instance
     * @throws IllegalArgumentException if shape type is not supported
     */
    public static Shape createShape(String type, HashMap<String, Double> properties) {
        IShapeFactory factory = factories.get(type);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown shape type: " + type);
        }
        return factory.createShape(properties);
    }
    
    /**
     * Register a new shape factory dynamically
     * This allows for plugin shapes to be added at runtime
     * 
     * @param type The shape type name
     * @param factory The factory instance
     */
    public static void registerFactory(String type, IShapeFactory factory) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Shape type cannot be null or empty");
        }
        if (factory == null) {
            throw new IllegalArgumentException("Factory cannot be null");
        }
        factories.put(type, factory);
        System.out.println("Registered new shape factory: " + type);
    }
    
    /**
     * Check if a shape type is supported
     * 
     * @param type The shape type to check
     * @return true if supported, false otherwise
     */
    public static boolean isShapeTypeSupported(String type) {
        return factories.containsKey(type);
    }
    
    /**
     * Get all supported shape types
     * 
     * @return Set of supported shape type names
     */
    public static Set<String> getSupportedShapeTypes() {
        return factories.keySet();
    }
    
    /**
     * Remove a registered factory (for testing or cleanup)
     * 
     * @param type The shape type to unregister
     * @return true if removed, false if not found
     */
    public static boolean unregisterFactory(String type) {
        return factories.remove(type) != null;
    }
    
    /**
     * Clear all factories and re-register defaults
     * Useful for testing or resetting
     */
    public static void reset() {
        factories.clear();
        registerDefaultFactories();
    }
}