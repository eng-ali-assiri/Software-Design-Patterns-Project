package paint.controller.command;

import java.util.Stack;
import java.util.List;
import java.util.ArrayList;

public class CommandManager {
    
    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;
    private final int maxHistorySize;
    
    public CommandManager() {
        this(100);
    }
    
    public CommandManager(int maxHistorySize) {
        if (maxHistorySize < 1) {
            throw new IllegalArgumentException("History size must be at least 1");
        }
        
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        this.maxHistorySize = maxHistorySize;
        
        System.out.println("CommandManager initialized with history size: " + maxHistorySize);
    }
    
    public void executeCommand(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null");
        }
        
        if (!command.canExecute()) {
            throw new IllegalStateException("Command cannot be executed: " + command.getDescription());
        }
        
        try {
            command.execute();
            undoStack.push(command);
            redoStack.clear();
            
            if (undoStack.size() > maxHistorySize) {
                undoStack.remove(0);
            }
            
            System.out.println("✓ Command executed: " + command.getDescription());
            
        } catch (Exception e) {
            System.err.println("✗ Failed to execute command: " + command.getDescription());
            throw new RuntimeException("Command execution failed", e);
        }
    }
    
    public boolean undo() {
        if (undoStack.isEmpty()) {
            System.out.println("✗ Cannot undo - no more history");
            return false;
        }
        
        try {
            Command command = undoStack.pop();
            
            if (!command.canUndo()) {
                undoStack.push(command);
                System.err.println("✗ Command cannot be undone: " + command.getDescription());
                return false;
            }
            
            command.undo();
            redoStack.push(command);
            
            System.out.println("✓ Undo successful: " + command.getDescription());
            return true;
            
        } catch (Exception e) {
            System.err.println("✗ Undo failed: " + e.getMessage());
            return false;
        }
    }
    
    public boolean redo() {
        if (redoStack.isEmpty()) {
            System.out.println("✗ Cannot redo - no redo history");
            return false;
        }
        
        try {
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
            
            System.out.println("✓ Redo successful: " + command.getDescription());
            return true;
            
        } catch (Exception e) {
            System.err.println("✗ Redo failed: " + e.getMessage());
            return false;
        }
    }
    
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }
    
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    
    public int getUndoCount() {
        return undoStack.size();
    }
    
    public int getRedoCount() {
        return redoStack.size();
    }
    
    public String getNextUndoDescription() {
        return undoStack.isEmpty() ? null : undoStack.peek().getDescription();
    }
    
    public String getNextRedoDescription() {
        return redoStack.isEmpty() ? null : redoStack.peek().getDescription();
    }
    
    public List<String> getCommandHistory() {
        List<String> history = new ArrayList<>();
        for (Command cmd : undoStack) {
            history.add(cmd.getDescription());
        }
        return history;
    }
    
    public void clearHistory() {
        undoStack.clear();
        redoStack.clear();
        System.out.println("Command history cleared");
    }
    
    public String getStatistics() {
        StringBuilder stats = new StringBuilder();
        stats.append("CommandManager Statistics:\n");
        stats.append("==========================\n");
        stats.append(String.format("Undo available: %d commands\n", undoStack.size()));
        stats.append(String.format("Redo available: %d commands\n", redoStack.size()));
        stats.append(String.format("Max history: %d commands\n", maxHistorySize));
        
        if (!undoStack.isEmpty()) {
            stats.append(String.format("Next undo: %s\n", getNextUndoDescription()));
        }
        if (!redoStack.isEmpty()) {
            stats.append(String.format("Next redo: %s\n", getNextRedoDescription()));
        }
        
        return stats.toString();
    }
}