package paint.observer;

import paint.model.Shape;

public interface ShapeObserver {
    
    void onShapeAdded(Shape shape);
    void onShapeRemoved(Shape shape);
    void onShapeModified(Shape oldShape, Shape newShape);
    void onCanvasCleared();
    
    default void onShapesLoaded() {
        onCanvasCleared();
        System.out.println("Observer notified: Shapes loaded");
    }
    

    default void update() {
        System.out.println("Observer: update() called");
    }
}