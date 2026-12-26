package texteditor.history;

import org.junit.Before;
import org.junit.Test;
import texteditor.command.Command;

import static org.junit.Assert.*;

public class CommandHistoryTest {

    private CommandHistory history;

    private static class IncrementCommand implements Command {
        private final int[] counter;
        IncrementCommand(int[] counter) { this.counter = counter; }
        @Override public void execute() { counter[0]++; }
        @Override public void undo()    { counter[0]--; }
        @Override public String getDescription() { return "Artir"; }
    }

    @Before
    public void setUp() {
        history = new CommandHistory();
    }

    @Test
    public void executeCommand_incrementsCounter() {
        int[] counter = {0};
        history.executeCommand(new IncrementCommand(counter));
        assertEquals(1, counter[0]);
    }

    @Test
    public void undo_reversesLastCommand() {
        int[] counter = {0};
        history.executeCommand(new IncrementCommand(counter));
        history.undo();
        assertEquals(0, counter[0]);
    }

    @Test
    public void redo_reappliesUndoneCommand() {
        int[] counter = {0};
        history.executeCommand(new IncrementCommand(counter));
        history.undo();
        history.redo();
        assertEquals(1, counter[0]);
    }

    @Test
    public void newCommand_clearsRedoStack() {
        int[] counter = {0};
        history.executeCommand(new IncrementCommand(counter));
        history.undo();
        history.executeCommand(new IncrementCommand(counter));
        assertFalse(history.canRedo());
    }

    @Test
    public void undo_onEmptyHistory_doesNothing() {
        assertFalse(history.canUndo());
        history.undo(); // exception firlatmamali
    }

    @Test
    public void canUndoAndCanRedo_correctStates() {
        int[] counter = {0};
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
        history.executeCommand(new IncrementCommand(counter));
        assertTrue(history.canUndo());
        assertFalse(history.canRedo());
        history.undo();
        assertFalse(history.canUndo());
        assertTrue(history.canRedo());
    }

    @Test
    public void clear_resetsBothStacks() {
        int[] counter = {0};
        history.executeCommand(new IncrementCommand(counter));
        history.clear();
        assertFalse(history.canUndo());
        assertFalse(history.canRedo());
    }

    @Test
    public void changeListener_seesFinalStateAfterExecute() {
        int[] counter = {0};
        boolean[] canUndoSeen = {false};
        history.addChangeListener(() -> canUndoSeen[0] = history.canUndo());
        history.executeCommand(new IncrementCommand(counter));
        assertTrue(canUndoSeen[0]); // dinleyici komut yığına eklendikten SONRA çağrılır
    }

    @Test
    public void changeListener_calledOnExecuteUndoRedoAndClear() {
        int[] counter = {0};
        int[] calls = {0};
        history.addChangeListener(() -> calls[0]++);
        history.executeCommand(new IncrementCommand(counter));
        history.undo();
        history.redo();
        history.clear();
        assertEquals(4, calls[0]);
    }

    @Test
    public void changeListener_notCalledWhenUndoOnEmptyHistory() {
        int[] calls = {0};
        history.addChangeListener(() -> calls[0]++);
        history.undo();
        history.redo();
        assertEquals(0, calls[0]);
    }
}
