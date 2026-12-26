package texteditor.model;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Observer (Subject)
 * Belge içeriğini tutar. Değişince tüm observer'lara bildirir.
 */
public class DocumentModel {

    private StringBuilder content  = new StringBuilder();
    private String filePath  = null;
    private boolean modified  = false;
    private final List<DocumentObserver> observers = new ArrayList<>();

    // Observer yönetimi
    public void addObserver(DocumentObserver obs)    {
        observers.add(obs); }
    public void removeObserver(DocumentObserver obs) {
        observers.remove(obs); }

    private void notifyObservers(DocumentChangeEvent evt) {
        // Kopya üzerinde gez: bir observer bildirim sırasında kendini silerse
        // (örn. kapanan FindDialog) ConcurrentModificationException oluşmasın.
        for (DocumentObserver o : new ArrayList<>(observers)) {
            o.onDocumentChanged(evt);
        }
    }

    // İçerik işlemleri
    public void setText(String text) {
        content  = new StringBuilder(text);
        modified = true;
        notifyObservers(new DocumentChangeEvent(
                DocumentChangeEvent.Type.TEXT_CHANGED, text));
    }

    public void markSaved(String path) {
        this.filePath = path;
        modified      = false;
        notifyObservers(new DocumentChangeEvent(
                DocumentChangeEvent.Type.SAVED, getText()));
    }

    public void markOpened(String path, String text) {
        this.filePath = path;
        content       = new StringBuilder(text);
        modified      = false;
        notifyObservers(new DocumentChangeEvent(
                DocumentChangeEvent.Type.FILE_OPENED, text));
    }

    /** Yeni (adsız, boş, kaydedilmiş sayılan) belge. */
    public void markNew() {
        markOpened(null, "");
    }

    public String  getText()     {
        return content.toString(); }
    public boolean isModified()  {
        return modified; }
    public String  getFilePath() {
        return filePath; }
}
