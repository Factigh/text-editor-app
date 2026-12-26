package texteditor.model;

/**
 * Observer pattern'de Subject'ten Observer'lara iletilen olay nesnesi.
 */
public class DocumentChangeEvent {

    public enum Type {
        TEXT_CHANGED,
        SAVED,
        FILE_OPENED,
        TITLE_CHANGED
    }

    private final Type   type;
    private final String newContent;

    public DocumentChangeEvent(Type type, String newContent) {
        this.type       = type;
        this.newContent = newContent;
    }

    public Type   getType()       { return type; }
    public String getNewContent() { return newContent; }
}
