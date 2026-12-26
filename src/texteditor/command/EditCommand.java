package texteditor.command;

import texteditor.model.DocumentModel;

/**
 * PATTERN: Command
 * Klavyeyle yapılan bir düzenlemeyi (yazma, silme) temsil eder.
 * Değişiklik JTextArea'da zaten yapılmıştır; execute() modeli yeni metinle eşitler,
 * undo() önceki metne döner. Redo, execute()'u tekrar çağırır.
 */
public class EditCommand implements Command {

    private final DocumentModel model;
    private final String before;   // düzenlemeden önceki metin
    private final String after;    // düzenlemeden sonraki metin

    public EditCommand(DocumentModel model, String before, String after) {
        this.model  = model;
        this.before = before;
        this.after  = after;
    }

    @Override
    public void execute() {
        model.setText(after);
    }

    @Override
    public void undo() {
        model.setText(before);
    }

    @Override
    public String getDescription() {
        return "Düzenleme";
    }
}
