package texteditor.command;

import org.junit.Test;
import texteditor.history.CommandHistory;
import texteditor.model.DocumentModel;

import static org.junit.Assert.*;

public class EditCommandTest {

    @Test
    public void execute_setsNewText_undo_restoresOldText() {
        DocumentModel model = new DocumentModel();
        model.setText("ab");
        EditCommand cmd = new EditCommand(model, "ab", "abc");
        cmd.execute();
        assertEquals("abc", model.getText());
        cmd.undo();
        assertEquals("ab", model.getText());
    }

    @Test
    public void history_undoRedoCycle_worksWithEditCommands() {
        DocumentModel model = new DocumentModel();
        CommandHistory history = new CommandHistory();
        history.executeCommand(new EditCommand(model, "", "a"));
        history.executeCommand(new EditCommand(model, "a", "ab"));
        history.undo();
        assertEquals("a", model.getText());
        history.undo();
        assertEquals("", model.getText());
        history.redo();
        history.redo();
        assertEquals("ab", model.getText());
    }
}
