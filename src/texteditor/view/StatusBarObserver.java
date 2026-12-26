package texteditor.view;

import texteditor.iterator.WordCountService;
import texteditor.model.DocumentChangeEvent;
import texteditor.model.DocumentModel;
import texteditor.model.DocumentObserver;
import texteditor.model.WordCountResult;

import javax.swing.JLabel;
import javax.swing.JTextArea;

/**
 * PATTERN: Observer (ConcreteObserver)
 * Model değişince durum çubuğunu (satır, sütun, kelime, karakter) günceller.
 * İmleç sadece hareket ettiğinde model değişmez; bu durumda refresh() doğrudan çağrılır.
 */
public class StatusBarObserver implements DocumentObserver {

    private final DocumentModel model;
    private final JTextArea     textArea;
    private final JLabel        label;

    public StatusBarObserver(DocumentModel model, JTextArea textArea, JLabel label) {
        this.model    = model;
        this.textArea = textArea;
        this.label    = label;
    }

    @Override
    public void onDocumentChanged(DocumentChangeEvent event) {
        refresh();
    }

    public void refresh() {
        try {
            int caretPos = textArea.getCaretPosition();
            int line  = textArea.getLineOfOffset(caretPos) + 1;
            int col   = caretPos - textArea.getLineStartOffset(line - 1) + 1;
            WordCountResult wc = WordCountService.count(model.getText());
            label.setText(String.format(
                    "  Satır: %d   Sütun: %d   |   Kelime: %d   Karakter: %d",
                    line, col, wc.getWords(), wc.getChars()));
        } catch (Exception ignored) {}
    }
}
