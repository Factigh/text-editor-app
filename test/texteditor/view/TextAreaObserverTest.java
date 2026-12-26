package texteditor.view;

import org.junit.Before;
import org.junit.Test;
import texteditor.model.DocumentModel;

import javax.swing.JTextArea;

import static org.junit.Assert.*;

public class TextAreaObserverTest {

    private DocumentModel model;
    private JTextArea textArea;

    @Before
    public void setUp() {
        model = new DocumentModel();
        textArea = new JTextArea();
        model.addObserver(new TextAreaObserver(textArea));
        model.markOpened("test.txt", "birinci satir\nikinci satir");
    }

    @Test
    public void textRemovedInMiddle_caretStaysAtChange() {
        model.setText("biriXYZnci satir\nikinci satir");
        assertEquals(7, textArea.getCaretPosition());
        model.setText("birinci satir\nikinci satir"); // geri alma
        assertEquals("birinci satir\nikinci satir", textArea.getText());
        assertEquals(4, textArea.getCaretPosition());
    }

    @Test
    public void repeatedCharacters_textIsStillCorrect() {
        String[] steps = {"aaa", "aaaa", "aa", "", "abab", "ab", "ba"};
        for (String s : steps) {
            model.setText(s);
            assertEquals(s, textArea.getText());
        }
    }
}
