package texteditor.history;
import texteditor.command.Command;
import java.util.ArrayDeque;
import java.util.Deque;
/**
 * PATTERN: Memento + Command Stack
 * Komutları iki ayrı stack'te tutar: undoStack ve redoStack.
 * undoStack: yapılan işlemler (Ctrl+Z ile geri alınabilir)
 * redoStack: geri alınan işlemler (Ctrl+Y ile yeniden yapılabilir)
 */
public class CommandHistory {
    private static final int MAX_HISTORY = 100;
//Yapılan işemleri tutan geri al yığını. LIFO (last in first out) mantığıyla çalışır.
    private final Deque<Command> undoStack = new ArrayDeque<>();
    //yapılan işlemleri geri getirmek için kullanılan yığın.
    private final Deque<Command> redoStack = new ArrayDeque<>();
    /**
     * Komutu çalıştırır, undo stack'e ekler, redo stack'i temizler.
     */
    public void executeCommand(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        // Geçmiş limitini aş
        if (undoStack.size() > MAX_HISTORY) {
            ((ArrayDeque<Command>) undoStack).pollLast();
        }
    }
    /**
     * Son işlemi geri alır.
     * @return geri alındıysa true, stack boşsa false
     */
    public boolean undo() {
        if (undoStack.isEmpty()) return false;
        Command cmd = undoStack.pop();
        cmd.undo();
        redoStack.push(cmd);
        return true;
    }
    /**
     * Geri alınan son işlemi yeniden yapar.
     * @return yeniden yapıldıysa true, stack boşsa false
     */
    public boolean redo() {
        if (redoStack.isEmpty()) return false;
        Command cmd = redoStack.pop();
        cmd.execute();
        undoStack.push(cmd);
        return true;
    }
    public boolean canUndo() { 
        return !undoStack.isEmpty(); }
    public boolean canRedo() { 
        return !redoStack.isEmpty(); }
    public String peekUndoDescription() {
        return undoStack.isEmpty() ? "" : undoStack.peek().getDescription();
    }
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
