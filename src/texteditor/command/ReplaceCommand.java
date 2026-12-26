package texteditor.command;

import texteditor.model.DocumentModel;

/**
 * PATTERN: Command
 * Bul ve değiştir işlemini temsil eder.
 */
public class ReplaceCommand implements Command {

    private final DocumentModel model;
    private final String target;
    private final String replacement;
    private       String snapshot;

    public ReplaceCommand(DocumentModel model, String target, String replacement) {//Constructor
        this.model = model;
        this.target = target;
        this.replacement = replacement;
    }

    @Override
    public void execute() {
        snapshot = model.getText();
        model.setText(snapshot.replace(target, replacement));
    }

    @Override
    public void undo() {
        model.setText(snapshot);
    }

    @Override
    public String getDescription() {
        return "Değiştirme: \"" + target + "\" → \"" + replacement + "\"";
    }
}
