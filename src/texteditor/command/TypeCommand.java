package texteditor.command;

import texteditor.model.DocumentModel;

/**
 * PATTERN: Command
 * Belgeye metin ekleme işlemini temsil eder.
 */
public class TypeCommand implements Command {

    private final DocumentModel model;
    private final String insertedText;
    private final int position;
    private String snapshot; // İşlemden önceki metni hafızada tutar.Daha sonrasında geri alma işleminde kullanılacak.

    public TypeCommand(DocumentModel model, String insertedText, int position) {//Constructor
        this.model        = model;
        this.insertedText = insertedText;
        this.position     = position;
    }
    @Override
    public void execute() {
        snapshot = model.getText();
        StringBuilder sb = new StringBuilder(snapshot);
        sb.insert(position, insertedText);// Metin ekleme
        model.setText(sb.toString());
    }
    @Override
    public void undo() {//geri alma işlemi
        model.setText(snapshot);
    }
    @Override
    public String getDescription() {
        return "Yazma: \"" + insertedText + "\"";
    }
}
