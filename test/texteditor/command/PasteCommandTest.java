package texteditor.command;

import org.junit.Before;
import org.junit.Test;
import texteditor.model.DocumentModel;

import static org.junit.Assert.*;

public class PasteCommandTest {

    private DocumentModel model;

    @Before
    public void setUp() {
        model = new DocumentModel();
        model.setText("abcdef");
    }

    @Test
    public void paste_withoutSelection_insertsAtPosition() {
        new PasteCommand(model, "ZZ", 3).execute();
        assertEquals("abcZZdef", model.getText());
    }

    @Test
    public void paste_withSelection_replacesSelectedText() {
        new PasteCommand(model, "ZZ", 0, 3).execute();
        assertEquals("ZZdef", model.getText());
    }

    @Test
    public void undo_afterReplacingSelection_restoresOriginal() {
        PasteCommand cmd = new PasteCommand(model, "ZZ", 0, 3);
        cmd.execute();
        cmd.undo();
        assertEquals("abcdef", model.getText());
    }
}
