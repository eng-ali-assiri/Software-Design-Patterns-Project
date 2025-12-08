package paint.controller;

import paint.model.Shape;
import paint.observer.ShapeObserver;
import paint.observer.ShapeSubject;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class DrawingEngineManager implements ShapeSubject {
    
    // ========== Singleton Implementation ==========
    
    private static final DrawingEngineManager instance = new DrawingEngineManager();
    
    private DrawingEngineManager() {
        this.shapeList = new ArrayList<>();
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        this.observers = new ArrayList<>();
        System.out.println("DrawingEngineManager instance created (Stage 3 - with Observer support)");
    }
    
    public static DrawingEngineManager getInstance() {
        return instance;
    }
    
    // ========== Instance Variables ==========
    
    private ArrayList<Shape> shapeList;
    private Stack<ArrayList<Shape>> undoStack;
    private Stack<ArrayList<Shape>> redoStack;
    private static final int MAX_HISTORY_SIZE = 20;
    
    // ========== NEW: Observer Pattern Variables ==========
    
    private List<ShapeObserver> observers;
    
    // ========== Observer Pattern Implementation ==========
    
    @Override
    public void addObserver(ShapeObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("Observer cannot be null");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println("✓ Observer registered: " + observer.getClass().getSimpleName());
        }
    }
    
    @Override
    public void removeObserver(ShapeObserver observer) {
        if (observers.remove(observer)) {
            System.out.println("✓ Observer unregistered: " + observer.getClass().getSimpleName());
        }
    }
    
    @Override
    public int getObserverCount() {
        return observers.size();
    }
    
    private void notifyShapeAdded(Shape shape) {
        System.out.println("→ Notifying " + observers.size() + " observers: shape added");
        for (ShapeObserver observer : observers) {
            try {
                observer.onShapeAdded(shape);
            } catch (Exception e) {
                System.err.println("✗ Observer notification failed: " + e.getMessage());
            }
        }
    }
    
    private void notifyShapeRemoved(Shape shape) {
        System.out.println("→ Notifying " + observers.size() + " observers: shape removed");
        for (ShapeObserver observer : observers) {
            try {
                observer.onShapeRemoved(shape);
            } catch (Exception e) {
                System.err.println("✗ Observer notification failed: " + e.getMessage());
            }
        }
    }
    
    private void notifyShapeModified(Shape oldShape, Shape newShape) {
        System.out.println("→ Notifying " + observers.size() + " observers: shape modified");
        for (ShapeObserver observer : observers) {
            try {
                observer.onShapeModified(oldShape, newShape);
            } catch (Exception e) {
                System.err.println("✗ Observer notification failed: " + e.getMessage());
            }
        }
    }
    
    private void notifyCanvasCleared() {
        System.out.println("→ Notifying " + observers.size() + " observers: canvas cleared");
        for (ShapeObserver observer : observers) {
            try {
                observer.onCanvasCleared();
            } catch (Exception e) {
                System.err.println("✗ Observer notification failed: " + e.getMessage());
            }
        }
    }
    
    private void notifyShapesLoaded() {
        System.out.println("→ Notifying " + observers.size() + " observers: shapes loaded");
        for (ShapeObserver observer : observers) {
            try {
                observer.onShapesLoaded();
            } catch (Exception e) {
                System.err.println("✗ Observer notification failed: " + e.getMessage());
            }
        }
    }
    // NEW
    private void notifyUpdate() {
        System.out.println("→ Notifying " + observers.size() + " observers: update");
        for (ShapeObserver observer : observers) {
            try {
                observer.update();
            } catch (Exception e) {
                System.err.println("✗ Observer notification failed: " + e.getMessage());
            }
        }
    }
    // ========== Update Method ==========

public void triggerUpdate() {
    notifyUpdate();
    System.out.println("✓ Update notification sent to all observers");
}
    // ========== NEW: Direct Methods for Command Pattern ==========
    
    public void addShapeDirectly(Shape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Cannot add null shape");
        }
        shapeList.add(shape);
        notifyShapeAdded(shape);
        System.out.println("✓ Shape added directly: " + shape.getClass().getSimpleName());
    }
    
    public void removeShapeDirectly(Shape shape) {
        if (shape == null) {
            return;
        }
        if (shapeList.remove(shape)) {
            notifyShapeRemoved(shape);
            System.out.println("✓ Shape removed directly: " + shape.getClass().getSimpleName());
        }
    }
    
    public void updateShapeDirectly(Shape oldShape, Shape newShape) {
        if (oldShape == null || newShape == null) {
            throw new IllegalArgumentException("Shapes cannot be null");
        }
        int index = shapeList.indexOf(oldShape);
        if (index != -1) {
            shapeList.set(index, newShape);
            notifyShapeModified(oldShape, newShape);
            System.out.println("✓ Shape updated directly at index " + index);
        }
    }
    
    public void addShapeAt(Shape shape, int index) {
        if (shape == null) {
            throw new IllegalArgumentException("Cannot add null shape");
        }
        if (index < 0 || index > shapeList.size()) {
            throw new IndexOutOfBoundsException("Invalid index: " + index);
        }
        shapeList.add(index, shape);
        notifyShapeAdded(shape);
        System.out.println("✓ Shape added at index " + index);
    }
    
    // ========== Old Methods (still work for backward compatibility) ==========
    
    public void addShape(Shape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Cannot add null shape");
        }
        saveState();
        shapeList.add(shape);
        notifyShapeAdded(shape);
    }
    
    public void removeShape(Shape shape) {
        if (shape == null) {
            return;
        }
        saveState();
        shapeList.remove(shape);
        notifyShapeRemoved(shape);
    }
    
    public void updateShape(Shape oldShape, Shape newShape) {
        if (oldShape == null || newShape == null) {
            throw new IllegalArgumentException("Shapes cannot be null");
        }
        saveState();
        int index = shapeList.indexOf(oldShape);
        if (index != -1) {
            shapeList.set(index, newShape);
            notifyShapeModified(oldShape, newShape);
        }
    }
    
    // ========== Shape Query Methods ==========
    
    public List<Shape> getShapes() {
        return new ArrayList<>(shapeList);
    }
    
    public Shape getShapeAt(int index) {
        return shapeList.get(index);
    }
    
    public int getShapeCount() {
        return shapeList.size();
    }
    
    public void clearShapes() {
        saveState();
        shapeList.clear();
        notifyCanvasCleared();
    }
    
    public void setShapeList(ArrayList<Shape> shapes) {
        if (shapes == null) {
            throw new IllegalArgumentException("Shape list cannot be null");
        }
        saveState();
        this.shapeList = shapes;
        notifyShapesLoaded();
    }
    
    // ========== Old Undo/Redo ==========
    
    private void saveState() {
        try {
            ArrayList<Shape> stateCopy = cloneShapeList(shapeList);
            undoStack.push(stateCopy);
            
            if (undoStack.size() > MAX_HISTORY_SIZE) {
                undoStack.remove(0);
            }
            
            redoStack.clear();
            
        } catch (CloneNotSupportedException e) {
            System.err.println("Error saving state: " + e.getMessage());
        }
    }
    
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        
        try {
            ArrayList<Shape> currentState = cloneShapeList(shapeList);
            redoStack.push(currentState);
            shapeList = undoStack.pop();
            notifyCanvasCleared();
            return true;
        } catch (CloneNotSupportedException e) {
            System.err.println("Error during undo: " + e.getMessage());
            return false;
        }
    }
    
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        
        try {
            ArrayList<Shape> currentState = cloneShapeList(shapeList);
            undoStack.push(currentState);
            shapeList = redoStack.pop();
            notifyCanvasCleared();
            return true;
        } catch (CloneNotSupportedException e) {
            System.err.println("Error during redo: " + e.getMessage());
            return false;
        }
    }
    
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }
    
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    
    public int getUndoSteps() {
        return undoStack.size();
    }
    
    public int getRedoSteps() {
        return redoStack.size();
    }
    
    private ArrayList<Shape> cloneShapeList(ArrayList<Shape> list) 
            throws CloneNotSupportedException {
        ArrayList<Shape> clonedList = new ArrayList<>();
        for (Shape shape : list) {
            clonedList.add(shape.cloneShape());
        }
        return clonedList;
    }
    
    // ========== Utility Methods ==========
    
    public void reset() {
        shapeList.clear();
        undoStack.clear();
        redoStack.clear();
        notifyCanvasCleared();
        System.out.println("DrawingEngineManager reset complete");
    }
    
    public String getStatistics() {
        return String.format(
            "DrawingEngineManager Statistics (Stage 3):\n" +
            "  Shapes: %d\n" +
            "  Observers: %d\n" +
            "  Old undo steps: %d\n" +
            "  Old redo steps: %d",
            shapeList.size(),
            observers.size(),
            undoStack.size(),
            redoStack.size()
        );
    }
    
    @Override
    protected Object clone() throws CloneNotSupportedException {
        throw new CloneNotSupportedException("Cannot clone singleton");
    }
}