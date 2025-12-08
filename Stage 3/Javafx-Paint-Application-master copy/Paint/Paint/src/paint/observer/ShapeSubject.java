package paint.observer;

public interface ShapeSubject {
    
    void addObserver(ShapeObserver observer);
    void removeObserver(ShapeObserver observer);
    
    default int getObserverCount() {
        return 0;
    }
}