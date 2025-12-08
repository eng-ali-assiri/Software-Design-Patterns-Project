package paint.controller.command;

public interface Command {
    void execute();
    void undo();
    String getDescription();
    
    default boolean canExecute() {
        return true;
    }
    
    default boolean canUndo() {
        return true;
    }
}