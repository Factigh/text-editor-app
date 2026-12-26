package texteditor.model;

/**
 * PATTERN: Observer (interface)
 * Tüm dinleyiciler bu arayüzü implement eder.
 */
public interface DocumentObserver {
    void onDocumentChanged(DocumentChangeEvent event);
}
