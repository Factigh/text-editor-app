package texteditor.view;

import texteditor.model.DocumentChangeEvent;
import texteditor.model.DocumentObserver;

import javax.swing.JTextArea;

/**
 * PATTERN: Observer (ConcreteObserver)
 * Model değişince metin alanını (JTextArea) günceller.
 * Metin alanını model -> ekran yönünde güncelleyen TEK yer burasıdır.
 */
public class TextAreaObserver implements DocumentObserver {

    private final JTextArea textArea;

    // Metin alanını bu sınıf güncellerken, alanın kendi DocumentListener'ı
    // bunu "kullanıcı yazdı" sanıp geçmişe kaydetmesin diye.
    private boolean updating = false;

    public TextAreaObserver(JTextArea textArea) {
        this.textArea = textArea;
    }

    /** Şu an model -> metin alanı güncellemesi sürüyor mu? */
    public boolean isUpdating() {
        return updating;
    }

    @Override
    public void onDocumentChanged(DocumentChangeEvent event) {
        DocumentChangeEvent.Type type = event.getType();
        if (type != DocumentChangeEvent.Type.TEXT_CHANGED
                && type != DocumentChangeEvent.Type.FILE_OPENED) {
            return;
        }
        // Kullanıcı klavyeyle yazdıysa metin zaten alanda; tekrar yazmaya gerek yok.
        if (!textArea.getText().equals(event.getNewContent())) {
            updating = true;
            try {
                applyChange(textArea.getText(), event.getNewContent());
            } finally {
                updating = false;
            }
        }
        if (type == DocumentChangeEvent.Type.FILE_OPENED) {
            textArea.setCaretPosition(0);
        }
    }

    /**
     * Metnin tamamını değil sadece değişen kısmını yazar ve imleci değişikliğin
     * sonuna koyar. Böylece Geri Al / Yeniden Yap imleci belge sonuna atmaz.
     */
    private void applyChange(String oldText, String newText) {
        int max = Math.min(oldText.length(), newText.length());
        int start = 0;                      // baştaki ortak kısım
        while (start < max && oldText.charAt(start) == newText.charAt(start)) start++;
        int oldEnd = oldText.length();      // sondaki ortak kısmın başladığı yer
        int newEnd = newText.length();
        while (oldEnd > start && newEnd > start
                && oldText.charAt(oldEnd - 1) == newText.charAt(newEnd - 1)) {
            oldEnd--;
            newEnd--;
        }
        textArea.replaceRange(newText.substring(start, newEnd), start, oldEnd);
        textArea.setCaretPosition(newEnd);
    }
}
