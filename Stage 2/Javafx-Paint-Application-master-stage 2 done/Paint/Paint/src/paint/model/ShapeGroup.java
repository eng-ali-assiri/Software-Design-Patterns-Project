// ============================================
// FILE: ShapeGroup.java
// Location: src/paint/model/
// ============================================

package paint.model;

import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Composite Pattern Implementation
 * 
 * ShapeGroup represents a composite of multiple shapes that can be
 * treated as a single shape. This allows for hierarchical composition
 * of shapes and uniform treatment of individual shapes and groups.
 */
public class ShapeGroup extends Shape {
    
    private List<Shape> children;
    private String groupName;
    
    /**
     * Default constructor for empty group
     */
    public ShapeGroup() {
        super();
        this.children = new ArrayList<>();
        this.groupName = "Group_" + System.currentTimeMillis();
    }
    
    /**
     * Constructor with initial shapes
     */
    public ShapeGroup(List<Shape> shapes) {
        this();
        if (shapes != null) {
            this.children.addAll(shapes);
            calculateBounds();
        }
    }
    
    /**
     * Constructor with start/end points (for consistency with other shapes)
     */
    public ShapeGroup(Point2D start, Point2D end, Color color) {
        this();
        setPosition(start);
        setEndPosition(end);
        setColor(color);
        setFillColor(Color.TRANSPARENT);
        calculateTopLeft();
    }
    
    // ========== Composite Operations ==========
    
    /**
     * Add a shape to the group
     */
    public void addShape(Shape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Cannot add null shape");
        }
        if (shape == this) {
            throw new IllegalArgumentException("Cannot add group to itself");
        }
        children.add(shape);
        calculateBounds();
    }
    
    /**
     * Remove a shape from the group
     */
    public void removeShape(Shape shape) {
        children.remove(shape);
        calculateBounds();
    }
    
    /**
     * Get all children shapes
     */
    public List<Shape> getChildren() {
        return new ArrayList<>(children); // Defensive copy
    }
    
    /**
     * Get number of shapes in the group
     */
    public int getChildCount() {
        return children.size();
    }
    
    /**
     * Check if group is empty
     */
    public boolean isEmpty() {
        return children.isEmpty();
    }
    
    /**
     * Clear all shapes from the group
     */
    public void clear() {
        children.clear();
        calculateBounds();
    }
    
    /**
     * Get shape at specific index
     */
    public Shape getChild(int index) {
        if (index < 0 || index >= children.size()) {
            throw new IndexOutOfBoundsException("Invalid child index: " + index);
        }
        return children.get(index);
    }
    
    // ========== Shape Operations (Composite Pattern) ==========
    
    /**
     * Draw all shapes in the group
     * This demonstrates the Composite pattern - treating a group
     * the same way as a single shape
     */
    @Override
    public void draw(Canvas canvas) {
        for (Shape shape : children) {
            shape.draw(canvas);
        }
        
        // Optionally draw selection rectangle around group
        if (isSelected()) {
            drawSelectionBounds(canvas);
        }
    }
    
    /**
     * Draw selection bounds around the group
     */
    private boolean selected = false;
    
    public void setSelected(boolean selected) {
        this.selected = selected;
    }
    
    public boolean isSelected() {
        return selected;
    }
    
    private void drawSelectionBounds(Canvas canvas) {
        if (children.isEmpty()) return;
        
        var gc = canvas.getGraphicsContext2D();
        gc.setStroke(Color.BLUE);
        gc.setLineDashes(5, 5); // Dashed line
        
        Point2D topLeft = getTopLeft();
        Point2D bottomRight = getBottomRight();
        
        double width = bottomRight.getX() - topLeft.getX();
        double height = bottomRight.getY() - topLeft.getY();
        
        gc.strokeRect(topLeft.getX(), topLeft.getY(), width, height);
        gc.setLineDashes(null); // Reset to solid line
    }
    
    /**
     * Set color for all shapes in the group
     */
    @Override
    public void setColor(Color color) {
        super.setColor(color);
        for (Shape shape : children) {
            shape.setColor(color);
        }
    }
    
    /**
     * Set fill color for all shapes in the group
     */
    @Override
    public void setFillColor(Color color) {
        super.setFillColor(color);
        for (Shape shape : children) {
            shape.setFillColor(color);
        }
    }
    
    /**
     * Move the entire group
     */
    @Override
    public void setTopLeft(Point2D newTopLeft) {
        if (children.isEmpty()) {
            super.setTopLeft(newTopLeft);
            return;
        }
        
        Point2D currentTopLeft = getTopLeft();
        Point2D offset = newTopLeft.subtract(currentTopLeft);
        
        // Move all children by the offset
        for (Shape shape : children) {
            Point2D childTopLeft = shape.getTopLeft();
            shape.setTopLeft(childTopLeft.add(offset));
        }
        
        super.setTopLeft(newTopLeft);
    }
    
    /**
     * Clone the entire group (deep copy)
     */
    @Override
    public Shape cloneShape() throws CloneNotSupportedException {
        ShapeGroup clonedGroup = new ShapeGroup();
        clonedGroup.groupName = this.groupName + "_copy";
        clonedGroup.setColor(this.getColor());
        clonedGroup.setFillColor(this.getFillColor());
        
        // Deep copy all children
        for (Shape child : children) {
            clonedGroup.addShape(child.cloneShape());
        }
        
        return clonedGroup;
    }
    
    // ========== Bounds Calculation ==========
    
    /**
     * Calculate the bounding box of all shapes in the group
     */
    private void calculateBounds() {
        if (children.isEmpty()) {
            return;
        }
        
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE;
        double maxY = Double.MIN_VALUE;
        
        for (Shape shape : children) {
            Point2D topLeft = shape.getTopLeft();
            Point2D bottomRight = getShapeBottomRight(shape);
            
            minX = Math.min(minX, topLeft.getX());
            minY = Math.min(minY, topLeft.getY());
            maxX = Math.max(maxX, bottomRight.getX());
            maxY = Math.max(maxY, bottomRight.getY());
        }
        
        setPosition(new Point2D(minX, minY));
        setEndPosition(new Point2D(maxX, maxY));
        super.setTopLeft(new Point2D(minX, minY));
    }
    
    /**
     * Get bottom-right corner of a shape
     */
    private Point2D getShapeBottomRight(Shape shape) {
        Point2D topLeft = shape.getTopLeft();
        Point2D end = shape.getEndPosition();
        
        double maxX = Math.max(topLeft.getX(), end.getX());
        double maxY = Math.max(topLeft.getY(), end.getY());
        
        return new Point2D(maxX, maxY);
    }
    
    /**
     * Get bottom-right corner of the group
     */
    private Point2D getBottomRight() {
        if (children.isEmpty()) {
            return getEndPosition();
        }
        
        double maxX = Double.MIN_VALUE;
        double maxY = Double.MIN_VALUE;
        
        for (Shape shape : children) {
            Point2D br = getShapeBottomRight(shape);
            maxX = Math.max(maxX, br.getX());
            maxY = Math.max(maxY, br.getY());
        }
        
        return new Point2D(maxX, maxY);
    }
    
    // ========== Properties Management ==========
    
    /**
     * Get properties of the group (includes all children)
     */
    @Override
    public Map<String, Double> getProperties() {
        super.getPropertiesToMap();
        Map<String, Double> props = super.getProperties();
        
        // Store number of children
        props.put("childCount", (double) children.size());
        
        // Store each child's properties with index prefix
        for (int i = 0; i < children.size(); i++) {
            Shape child = children.get(i);
            Map<String, Double> childProps = child.getProperties();
            
            // Store child type
            props.put("child_" + i + "_type", (double) child.getClass().getSimpleName().hashCode());
            props.put("child_" + i + "_className", (double) child.getClass().getSimpleName().hashCode());
            
            // Store child properties with prefix
            for (Map.Entry<String, Double> entry : childProps.entrySet()) {
                props.put("child_" + i + "_" + entry.getKey(), entry.getValue());
            }
        }
        
        return props;
    }
    
    /**
     * Set properties of the group (reconstructs children)
     */
    @Override
    public void setProperties(Map<String, Double> properties) {
        super.setProperties(properties);
        
        children.clear();
        
        int childCount = properties.getOrDefault("childCount", 0.0).intValue();
        
        // Reconstruct children from properties
        // Note: This is simplified - in production, you'd need to store
        // the actual class names and use reflection or factory to recreate
        
        calculateBounds();
    }
    
    // ========== Utility Methods ==========
    
    /**
     * Get group name
     */
    public String getGroupName() {
        return groupName;
    }
    
    /**
     * Set group name
     */
    public void setGroupName(String name) {
        this.groupName = name;
    }
    
    /**
     * Check if a point is inside the group's bounding box
     */
    public boolean containsPoint(Point2D point) {
        Point2D topLeft = getTopLeft();
        Point2D bottomRight = getBottomRight();
        
        return point.getX() >= topLeft.getX() &&
               point.getX() <= bottomRight.getX() &&
               point.getY() >= topLeft.getY() &&
               point.getY() <= bottomRight.getY();
    }
    
    /**
     * Get total number of shapes (including nested groups)
     */
    public int getTotalShapeCount() {
        int count = 0;
        for (Shape child : children) {
            if (child instanceof ShapeGroup) {
                count += ((ShapeGroup) child).getTotalShapeCount();
            } else {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Flatten the group (get all shapes recursively)
     */
    public List<Shape> getAllShapes() {
        List<Shape> allShapes = new ArrayList<>();
        for (Shape child : children) {
            if (child instanceof ShapeGroup) {
                allShapes.addAll(((ShapeGroup) child).getAllShapes());
            } else {
                allShapes.add(child);
            }
        }
        return allShapes;
    }
    
    @Override
    public String toString() {
        return "ShapeGroup{" +
               "name='" + groupName + '\'' +
               ", children=" + children.size() +
               ", totalShapes=" + getTotalShapeCount() +
               '}';
    }
}