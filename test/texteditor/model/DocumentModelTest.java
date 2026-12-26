package texteditor.model;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DocumentModelTest {

    private DocumentModel model;

    @Before
    public void setUp() {
        model = new DocumentModel();
        System.out.println("--- Yeni test basliyor ---");
    }

    @Test
    public void initialState_isEmptyAndUnmodified() {
        System.out.println("TEST: Baslangic durumu kontrol ediliyor...");
        assertEquals("", model.getText());
        assertFalse(model.isModified());
        assertNull(model.getFilePath());
        System.out.println("SONUC: Model bos, modified=false, filePath=null -> GECTI");
    }

    @Test
    public void setText_updatesTextAndSetsModified() {
        System.out.println("TEST: setText metni guncelliyor mu?");
        model.setText("Merhaba dunya");
        System.out.println("  Beklenen metin : 'Merhaba dunya'");
        System.out.println("  Gelen metin    : '" + model.getText() + "'");
        System.out.println("  Modified       : " + model.isModified());
        assertEquals("Merhaba dunya", model.getText());
        assertTrue(model.isModified());
        System.out.println("SONUC: Metin ve modified bayragi dogru -> GECTI");
    }


    @Test
    public void markSaved_setsFilePathAndClearsModified() {
        System.out.println("TEST: markSaved dosya yolunu kaydediyor mu?");
        model.setText("bir sey");
        model.markSaved("C:/belgeler/dosya.txt");
        System.out.println("  Dosya yolu : " + model.getFilePath());
        System.out.println("  Modified   : " + model.isModified());
        assertEquals("C:/belgeler/dosya.txt", model.getFilePath());
        assertFalse(model.isModified());
        System.out.println("SONUC: Dosya yolu kaydedildi, modified=false -> GECTI");
    }

    @Test
    public void markSaved_notifiesObserverWithSavedType() {
        System.out.println("TEST: markSaved SAVED eventi gonderiyor mu?");
        List<DocumentChangeEvent> events = new ArrayList<>();
        model.addObserver(events::add);
        model.setText("icerik");
        model.markSaved("dosya.txt");
        DocumentChangeEvent lastEvent = events.get(events.size() - 1);
        System.out.println("  Son event tipi: " + lastEvent.getType());
        assertEquals(DocumentChangeEvent.Type.SAVED, lastEvent.getType());
        System.out.println("SONUC: SAVED eventi alindi -> GECTI");
    }

    @Test
    public void markOpened_setsTextAndFilePath() {
        System.out.println("TEST: markOpened metni ve dosya yolunu ayarliyor mu?");
        model.markOpened("C:/test.txt", "acilan icerik");
        System.out.println("  Metin      : " + model.getText());
        System.out.println("  Dosya yolu : " + model.getFilePath());
        System.out.println("  Modified   : " + model.isModified());
        assertEquals("acilan icerik", model.getText());
        assertEquals("C:/test.txt", model.getFilePath());
        assertFalse(model.isModified());
        System.out.println("SONUC: Metin ve yol dogru, modified=false -> GECTI");
    }

    @Test
    public void markNew_clearsTextAndPathAndModified() {
        model.markOpened("C:/test.txt", "eski icerik");
        model.setText("degisti");
        model.markNew();
        assertEquals("", model.getText());
        assertNull(model.getFilePath());
        assertFalse(model.isModified());
    }

    @Test
    public void markSaved_withNullPath_doesNotBreakObservers() {
        List<DocumentChangeEvent> events = new ArrayList<>();
        model.addObserver(events::add);
        model.markSaved(null);
        assertEquals(DocumentChangeEvent.Type.SAVED, events.get(0).getType());
        assertNull(model.getFilePath());
    }

    @Test
    public void markNew_notifiesObserverWithFileOpenedType() {
        List<DocumentChangeEvent> events = new ArrayList<>();
        model.addObserver(events::add);
        model.markNew();
        assertEquals(DocumentChangeEvent.Type.FILE_OPENED, events.get(0).getType());
        assertEquals("", events.get(0).getNewContent());
    }

    @Test
    public void setText_notifiesAllObserversWithNewContent() {
        List<String> a = new ArrayList<>();
        List<String> b = new ArrayList<>();
        model.addObserver(e -> a.add(e.getNewContent()));
        model.addObserver(e -> b.add(e.getNewContent()));
        model.setText("yeni");
        assertEquals(1, a.size());
        assertEquals("yeni", a.get(0));
        assertEquals("yeni", b.get(0));
    }

    @Test
    public void removedObserver_isNotNotified() {
        List<DocumentChangeEvent> events = new ArrayList<>();
        DocumentObserver obs = events::add;
        model.addObserver(obs);
        model.removeObserver(obs);
        model.setText("x");
        assertTrue(events.isEmpty());
    }

    @Test
    public void observerRemovingItselfDuringNotification_doesNotCrash() {
        List<String> second = new ArrayList<>();
        model.addObserver(new DocumentObserver() {
            @Override public void onDocumentChanged(DocumentChangeEvent e) {
                model.removeObserver(this); // kendini bildirim sırasında siler
            }
        });
        model.addObserver(e -> second.add(e.getNewContent()));
        model.setText("a");
        model.setText("b");
        assertEquals(2, second.size()); // ikinci observer her iki bildirimi de aldı
    }
}
