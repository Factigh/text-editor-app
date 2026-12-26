package texteditor.command;

import texteditor.model.DocumentModel;

/**
 * PATTERN: Command
 * Panodaki metni belgeye yapıştırma işlemini temsil eder.
 * Seçili bir alan varsa yapıştırılan metin seçili alanın yerine geçer (Notepad gibi).
 */
public class PasteCommand implements Command {

    private final DocumentModel model;
    private final String clipboardText; //Panadon gelen metin
    private final int start;            // yapıştırmanın başladığı konum
    private final int end;              // değiştirilecek alanın sonu (start ile aynıysa sadece ekleme)
    private String snapshot;

    /** Seçim yok: metni position konumuna ekler. */
    public PasteCommand(DocumentModel model, String clipboardText, int position) {//Constructor
        this(model, clipboardText, position, position);
    }

    /** Seçim var: [start, end) aralığını panodaki metinle değiştirir. */
    public PasteCommand(DocumentModel model, String clipboardText, int start, int end) {
        this.model = model;
        this.clipboardText = clipboardText;
        this.start = start;
        this.end   = end;
    }

    @Override
    public void execute() {
        snapshot = model.getText();
        StringBuilder sb = new StringBuilder(snapshot);
        sb.replace(start, end, clipboardText);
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
