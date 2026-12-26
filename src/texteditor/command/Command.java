package texteditor.command;

/**
 * PATTERN: Command (interface)
 * Her kullanıcı işlemi bu arayüzü implement eden bir nesne olur.
 */
public interface Command {
    void   execute();
    void   undo();
    String getDescription();
}
