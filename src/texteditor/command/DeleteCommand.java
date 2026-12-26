package texteditor.command;

import texteditor.model.DocumentModel;

/**
 * PATTERN: Command
 * Belgeden metin silme işlemini temsil eder.
 */
public class DeleteCommand implements Command {
    private final DocumentModel model;
    private final int start;//Silinecek metnin başı
    private final int end;//silinecek metnin sonu
    private String deletedText;
    private String snapshot;
    public DeleteCommand(DocumentModel model, int start, int end) { //Constructor
        this.model = model;
        this.start = start;
        this.end   = end;
    }
    @Override
    public void execute() {
        snapshot = model.getText();
        deletedText = snapshot.substring(start, end);
        StringBuilder sb = new StringBuilder(snapshot);
        sb.delete(start, end);
        model.setText(sb.toString());
    }
    @Override
    public void undo() {
        model.setText(snapshot);
    }
    @Override
    public String getDescription() {
        return "Silme: \"" + (deletedText != null ? deletedText : "") + "\"";
    }
}
