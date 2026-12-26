package texteditor.view;

import texteditor.model.DocumentChangeEvent;
import texteditor.model.DocumentModel;
import texteditor.model.DocumentObserver;

import javax.swing.JFrame;
import java.io.File;

/**
 * PATTERN: Observer (ConcreteObserver)
 * Model değişince pencere başlığını günceller:
 * "Adsız — TextEditor", "not.txt — TextEditor", değişiklik varsa başına "*".
 */
public class TitleObserver implements DocumentObserver {

    private final JFrame        frame;
    private final DocumentModel model;

    public TitleObserver(JFrame frame, DocumentModel model) {
        this.frame = frame;
        this.model = model;
    }

    @Override
    public void onDocumentChanged(DocumentChangeEvent event) {
        String name = (model.getFilePath() != null)
                ? new File(model.getFilePath()).getName()
                : "Adsız";
        frame.setTitle((model.isModified() ? "*" : "") + name + " — TextEditor");
    }
}
