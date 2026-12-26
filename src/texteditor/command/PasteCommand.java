package texteditor.command;

import texteditor.model.DocumentModel;

/**
 * PATTERN: Command
 * Panodaki metni belgeye yapıştırma işlemini temsil eder.
 */
public class PasteCommand implements Command {

    private final DocumentModel model;
    private final String clipboardText; //Panadon gelen metin
    private final int position;
    private String snapshot;

    public PasteCommand(DocumentModel model, String clipboardText, int position) {//Constructor
        this.model = model;
        this.clipboardText = clipboardText;
        this.position  = position;
    }

    @Override
    public void execute() {
        snapshot = model.getText();
        StringBuilder sb = new StringBuilder(snapshot);
        sb.insert(position, clipboardText);
        model.setText(sb.toString());
    }

    @Override
    public void undo() {
        model.setText(snapshot);
    }

    @Override
    public String getDescription() {
        return "Yapıştırma"; // menüde gözükecek yazı
    }
}
