// ============================================
// FILE: DrawingEngineManager.java
// ============================================
package paint.controller;

import paint.model.Shape;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Singleton Pattern Implementation
 * 
 * Manages the drawing engine with a single instance across the application.
 * Handles shape storage, undo/redo operations, and provides centralized
 * access to shape operations.
 * 
 * Thread-safe using eager initialization.
 */
public class DrawingEngineManager {
    
    // ========== Singleton Implementation ==========
    
    /**
     * Single instance - created eagerly (thread-safe)
     */
    private static final DrawingEngineManager instance = new DrawingEngineManager();
    
    /**
     * Private constructor prevents external instantiation
     * This ensures only ONE instance exists
     */
    private DrawingEngineManager() {
        this.shapeList = new ArrayList<>();
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        System.out.println("DrawingEngineManager instance created");
    }
    
    /**
     * Global access point to the singleton instance
     * 
     * @return The single DrawingEngineManager instance
     */
    public static DrawingEngineManager getInstance() {
        return instance;
    }
    
    // ========== Instance Variables ==========
    
    /**
     * Current list of shapes on the canvas
     */
    private ArrayList<Shape> shapeList;
    
    /**
     * Stack for undo operations (limited to 20 steps)
     */
    private Stack<ArrayList<Shape>> undoStack;
    
    /**
     * Stack for redo operations
     */
    private Stack<ArrayList<Shape>> redoStack;
    
    /**
     * Maximum undo/redo history size
     */
    private static final int MAX_HISTORY_SIZE = 20;
    
    // ========== Shape Management Methods ==========
    
    /**
     * Add a new shape to the canvas
     * Automatically saves state for undo
     * 
     * @param shape The shape to add
     */
    public void addShape(Shape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Cannot add null shape");
        }
        saveState();
        shapeList.add(shape);
    }
    
    /**
     * Remove a shape from the canvas
     * Automatically saves state for undo
     * 
     * @param shape The shape to remove
     */
    public void removeShape(Shape shape) {
        if (shape == null) {
            return;
        }
        saveState();
        shapeList.remove(shape);
    }
    
    /**
     * Update an existing shape with a new one
     * Automatically saves state for undo
     * 
     * @param oldShape The shape to replace
     * @param newShape The new shape
     */
    public void updateShape(Shape oldShape, Shape newShape) {
        if (oldShape == null || newShape == null) {
            throw new IllegalArgumentException("Shapes cannot be null");
        }
        saveState();
        int index = shapeList.indexOf(oldShape);
        if (index != -1) {
            shapeList.set(index, newShape);
        }
    }
    
    /**
     * Get all shapes currently on the canvas
     * Returns a defensive copy to prevent external modification
     * 
     * @return List of all shapes
     */
    public List<Shape> getShapes() {
        return new ArrayList<>(shapeList);
    }
    
    /**
     * Get shape at specific index
     * 
     * @param index The index
     * @return Shape at that index
     * @throws IndexOutOfBoundsException if index is invalid
     */
    public Shape getShapeAt(int index) {
        return shapeList.get(index);
    }
    
    /**
     * Get the number of shapes
     * 
     * @return Number of shapes
     */
    public int getShapeCount() {
        return shapeList.size();
    }
    
    /**
     * Clear all shapes from the canvas
     * Automatically saves state for undo
     */
    public void clearShapes() {
        saveState();
        shapeList.clear();
    }
    
    /**
     * Replace entire shape list (used for loading from file)
     * 
     * @param shapes New list of shapes
     */
    public void setShapeList(ArrayList<Shape> shapes) {
        if (shapes == null) {
            throw new IllegalArgumentException("Shape list cannot be null");
        }
        saveState();
        this.shapeList = shapes;
    }
    
    // ========== Undo/Redo Operations ==========
    
    /**
     * Save current state to undo stack
     * Called automatically before any modification
     */
    private void saveState() {
        try {
            ArrayList<Shape> stateCopy = cloneShapeList(shapeList);
            undoStack.push(stateCopy);
            
            // Limit history size to prevent memory issues
            if (undoStack.size() > MAX_HISTORY_SIZE) {
                undoStack.remove(0); // Remove oldest state
            }
            
            // Clear redo stack when new action is performed
            redoStack.clear();
            
        } catch (CloneNotSupportedException e) {
            System.err.println("Error saving state: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Undo the last operation
     * 
     * @return true if undo was successful, false if no more history
     */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        
        try {
            // Save current state to redo stack
            ArrayList<Shape> currentState = cloneShapeList(shapeList);
            redoStack.push(currentState);
            
            // Restore previous state
            shapeList = undoStack.pop();
            
            return true;
            
        } catch (CloneNotSupportedException e) {
            System.err.println("Error during undo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Redo the last undone operation
     * 
     * @return true if redo was successful, false if no redo history
     */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        
        try {
            // Save current state to undo stack
            ArrayList<Shape> currentState = cloneShapeList(shapeList);
            undoStack.push(currentState);
            
            // Restore redo state
            shapeList = redoStack.pop();
            
            return true;
            
        } catch (CloneNotSupportedException e) {
            System.err.println("Error during redo: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Check if undo is available
     * 
     * @return true if undo is possible
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }
    
    /**
     * Check if redo is available
     * 
     * @return true if redo is possible
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    
    /**
     * Get number of undo steps available
     * 
     * @return Number of undo steps
     */
    public int getUndoSteps() {
        return undoStack.size();
    }
    
    /**
     * Get number of redo steps available
     * 
     * @return Number of redo steps
     */
    public int getRedoSteps() {
        return redoStack.size();
    }
    
    // ========== Helper Methods ==========
    
    /**
     * Clone the shape list for undo/redo
     * 
     * @param list The list to clone
     * @return Deep copy of the list
     * @throws CloneNotSupportedException if cloning fails
     */
    private ArrayList<Shape> cloneShapeList(ArrayList<Shape> list) 
            throws CloneNotSupportedException {
        ArrayList<Shape> clonedList = new ArrayList<>();
        for (Shape shape : list) {
            clonedList.add(shape.cloneShape());
        }
        return clonedList;
    }
    
    /**
     * Reset the entire drawing engine
     * Clears all shapes and history
     * Useful for starting fresh or testing
     */
    public void reset() {
        shapeList.clear();
        undoStack.clear();
        redoStack.clear();
        System.out.println("DrawingEngineManager reset complete");
    }
    
    /**
     * Get statistics about the engine state
     * Useful for debugging
     * 
     * @return String with engine statistics
     */
    public String getStatistics() {
        return String.format(
            "DrawingEngineManager Statistics:\n" +
            "  Shapes: %d\n" +
            "  Undo steps: %d\n" +
            "  Redo steps: %d\n" +
            "  Max history: %d",
            shapeList.size(),
            undoStack.size(),
            redoStack.size(),
            MAX_HISTORY_SIZE
        );
    }
    
    // ========== Prevent Cloning and Serialization ==========
    
    /**
     * Prevent cloning of singleton
     */
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Cannot clone singleton");
    }
}