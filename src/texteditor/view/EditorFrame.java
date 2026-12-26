package texteditor.view;

import texteditor.app.EditorApp;
import texteditor.model.DocumentModel;
import texteditor.model.DocumentObserver;
import texteditor.model.DocumentChangeEvent;
import texteditor.command.*;
import texteditor.history.CommandHistory;
import texteditor.iterator.WordCountService;
import texteditor.model.WordCountResult;
import texteditor.search.SearchContext;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;

/**
 * PATTERN: Observer (Listener) — Model değişince bu sınıf güncellenir.
 * Ana editör penceresi (JFrame).
 */
public class EditorFrame extends JFrame implements DocumentObserver {

    private final DocumentModel  model;
    private final CommandHistory history;
    private final SearchContext  searchContext;

    private JTextArea  textArea;
    private JLabel     statusLabel;
    private JMenuItem  undoItem;
    private JMenuItem  redoItem;

    // Model->UI güncellemesini tetikleyen kendi değişikliği mi?
    private boolean updatingFromModel = false;

    public EditorFrame() {
        model         = new DocumentModel();
        history       = new CommandHistory();
        searchContext = new SearchContext();

        model.addObserver(this); // Observer kaydı

        initUI();
        initMenu();
        initTextAreaListener();

        setTitle("TextEditor");
        setSize(900, 600);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) { onExit(); }
        });
    }

    // ── UI kurulumu ──────────────────────────────────────────────
    private void initUI() {
        textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setMargin(new Insets(6, 8, 6, 8));
        JScrollPane scroll = new JScrollPane(textArea);

        statusLabel = new JLabel(" Satır: 1   Sütun: 1   |   Kelime: 0   Karakter: 0");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        add(scroll,      BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    // ── Menü kurulumu ────────────────────────────────────────────
    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();

        // ─ File ─
        JMenu fileMenu = new JMenu("Dosya");
        fileMenu.setMnemonic(KeyEvent.VK_D);

        JMenuItem newItem   = new JMenuItem("Yeni");
        JMenuItem openItem  = new JMenuItem("Aç...");
        JMenuItem saveItem  = new JMenuItem("Kaydet");
        JMenuItem saveAsItem= new JMenuItem("Farklı Kaydet...");
        JMenuItem exitItem  = new JMenuItem("Çıkış");

        newItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveAsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK));

        newItem.addActionListener(e    -> onNew());
        openItem.addActionListener(e   -> onOpen());
        saveItem.addActionListener(e   -> onSave());
        saveAsItem.addActionListener(e -> onSaveAs());
        exitItem.addActionListener(e   -> onExit());

        fileMenu.add(newItem); fileMenu.add(openItem);
        fileMenu.addSeparator();
        fileMenu.add(saveItem); fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // ─ Edit ─
        JMenu editMenu = new JMenu("Düzenle");
        editMenu.setMnemonic(KeyEvent.VK_U);

        undoItem = new JMenuItem("Geri Al");
        redoItem = new JMenuItem("Yeniden Yap");
        JMenuItem cutItem     = new JMenuItem("Kes");
        JMenuItem copyItem    = new JMenuItem("Kopyala");
        JMenuItem pasteItem   = new JMenuItem("Yapıştır");
        JMenuItem selectAllItem = new JMenuItem("Tümünü Seç");

        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        cutItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        copyItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        pasteItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));
        selectAllItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));

        undoItem.setEnabled(false);
        redoItem.setEnabled(false);

        undoItem.addActionListener(e  -> onUndo());
        redoItem.addActionListener(e  -> onRedo());
        cutItem.addActionListener(e   -> onCut());
        copyItem.addActionListener(e  -> textArea.copy());
        pasteItem.addActionListener(e -> onPaste());
        selectAllItem.addActionListener(e -> textArea.selectAll());

        editMenu.add(undoItem); editMenu.add(redoItem);
        editMenu.addSeparator();
        editMenu.add(cutItem); editMenu.add(copyItem); editMenu.add(pasteItem);
        editMenu.addSeparator();
        editMenu.add(selectAllItem);

        // ─ Find ─
        JMenu findMenu = new JMenu("Ara");
        JMenuItem findItem = new JMenuItem("Bul / Değiştir...");
        findItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK));
        findItem.addActionListener(e -> openFindDialog());
        findMenu.add(findItem);

        // ─ View ─
        JMenu viewMenu = new JMenu("Görünüm");
        JMenuItem wordCountItem = new JMenuItem("Kelime Sayısı");
        wordCountItem.addActionListener(e -> showWordCount());
        viewMenu.add(wordCountItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(findMenu);
        menuBar.add(viewMenu);
        setJMenuBar(menuBar);
    }

    // ── TextArea degisince modeli guncelle ───────────────────────
    private void initTextAreaListener() {

        // 1) Klavye kisayollarini textArea uzerinde yakala →
        //    kendi Command metodlarimiza yonlendir.
        //    Boylece Ctrl+V / Ctrl+X / Ctrl+Z / Ctrl+Y hepsi
        //    menudeki ayni metodu cagirır — tek kayit noktasi.
        InputMap  im = textArea.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap am = textArea.getActionMap();

        // Ctrl+V → onPaste()
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK), "paste-cmd");
        am.put("paste-cmd", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { onPaste(); }
        });

        // Ctrl+X → onCut()
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK), "cut-cmd");
        am.put("cut-cmd", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { onCut(); }
        });

        // Ctrl+Z → onUndo()
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo-cmd");
        am.put("undo-cmd", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { onUndo(); }
        });

        // Ctrl+Y → onRedo()
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK), "redo-cmd");
        am.put("redo-cmd", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { onRedo(); }
        });

        // 2) DocumentListener: sadece model senkronizasyonu + status bar.
        //    History'ye KAYIT YAPMIYOR — onPaste/onCut/syncToModel'dan gelir.
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { syncToModel(); }
            @Override public void removeUpdate(DocumentEvent e)  { syncToModel(); }
            @Override public void changedUpdate(DocumentEvent e) {}

            private void syncToModel() {
                if (updatingFromModel) return;

                // Klavyeyle direkt yazilan karakterler (harf, silme vb.)
                // updatingFromModel=false demek: bu degisiklik onPaste/onCut
                // disinda geldi, yani normal klavye girisi.
                final String before = model.getText();
                final String after  = textArea.getText();
                if (before.equals(after)) return;

                updatingFromModel = true;
                model.setText(after);
                updatingFromModel = false;

                // Klavye girisini de Command olarak kaydet (geri alinabilsin)
                history.executeCommand(new Command() {
                    boolean executed = true; // zaten textArea'da uygulanmis
                    @Override public void execute() {
                        if (!executed) { model.setText(after); }
                        executed = true;
                    }
                    @Override public void undo() {
                        model.setText(before);
                        executed = false;
                    }
                    @Override public String getDescription() { return "Duzenleme"; }
                });

                updateStatusBar();
                updateUndoRedo();
            }
        });

        textArea.addCaretListener(e -> updateStatusBar());
    }

    // ── Observer callback ────────────────────────────────────────
    @Override
    public void onDocumentChanged(DocumentChangeEvent event) {
        switch (event.getType()) {
            case TEXT_CHANGED -> {
                if (!updatingFromModel) {
                    updatingFromModel = true;
                    textArea.setText(event.getNewContent());
                    updatingFromModel = false;
                }
                String title = (model.getFilePath() != null
                        ? new File(model.getFilePath()).getName()
                        : "Adsız");
                setTitle("*" + title + " — TextEditor");
            }
            case SAVED -> {
                String name = new File(model.getFilePath()).getName();
                setTitle(name + " — TextEditor");
            }
            case FILE_OPENED -> {
                updatingFromModel = true;
                textArea.setText(event.getNewContent());
                textArea.setCaretPosition(0);
                updatingFromModel = false;
                String name = new File(model.getFilePath()).getName();
                setTitle(name + " — TextEditor");
                history.clear();
            }
        }
        updateStatusBar();
        updateUndoRedo();
    }

    // ── Dosya işlemleri ──────────────────────────────────────────
    private void onNew() {
        if (confirmDiscard()) {
            model.setText("");
            model.markSaved(null);
            textArea.setText("");
            setTitle("Adsız — TextEditor");
            history.clear();
        }
    }

    private void onOpen() {
        if (!confirmDiscard()) return;
        JFileChooser fc = new JFileChooser(EditorApp.getInstance().getLastOpenedDir());
        fc.setFileFilter(new FileNameExtensionFilter("Metin Dosyaları (*.txt)", "txt"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            EditorApp.getInstance().setLastOpenedDir(f.getParent());
            try {
                String content = Files.readString(f.toPath());
                model.markOpened(f.getAbsolutePath(), content);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Dosya açılamadı:\n" + ex.getMessage(),
                        "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onSave() {
        if (model.getFilePath() == null) { onSaveAs(); return; }
        writeFile(model.getFilePath());
    }

    private void onSaveAs() {
        JFileChooser fc = new JFileChooser(EditorApp.getInstance().getLastOpenedDir());
        fc.setFileFilter(new FileNameExtensionFilter("Metin Dosyaları (*.txt)", "txt"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = fc.getSelectedFile().getAbsolutePath();
            if (!path.endsWith(".txt")) path += ".txt";
            writeFile(path);
        }
    }

    private void writeFile(String path) {
        try {
            Files.writeString(Path.of(path), model.getText());
            model.markSaved(path);
            EditorApp.getInstance().setLastOpenedDir(new File(path).getParent());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Kaydedilemedi:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onExit() {
        if (confirmDiscard()) System.exit(0);
    }

    private boolean confirmDiscard() {
    if (!model.isModified()) return true;
    Object[] options = {"Evet", "Hayır", "İptal"};
    int r = JOptionPane.showOptionDialog(this,
            "Kaydedilmemiş değişiklikler var. Kaydetmek ister misiniz?",
            "Uyarı",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null, options, options[0]);
    if (r == 0) {
        onSave();
        return !model.isModified();
    }
    return r == 1;
}

    // ── Düzenleme işlemleri ──────────────────────────────────────
    private void onUndo() {
        if (history.undo()) {
            updatingFromModel = true;
            textArea.setText(model.getText());
            updatingFromModel = false;
            updateUndoRedo();
        }
    }

    private void onRedo() {
        if (history.redo()) {
            updatingFromModel = true;
            textArea.setText(model.getText());
            updatingFromModel = false;
            updateUndoRedo();
        }
    }

    private void onCut() {
        String selected = textArea.getSelectedText();
        if (selected == null || selected.isEmpty()) return;
        int start = textArea.getSelectionStart();
        int end   = textArea.getSelectionEnd();

        // Panoya kopyala
        Clipboard cb = Toolkit.getDefaultToolkit().getSystemClipboard();
        cb.setContents(new StringSelection(selected), null);

        // updatingFromModel=true: DocumentListener bu degisikligi
        // tekrar history'ye kaydetmesin
        updatingFromModel = true;
        DeleteCommand cmd = new DeleteCommand(model, start, end);
        history.executeCommand(cmd);
        // Observer (onDocumentChanged) textArea'yi zaten gunceller
        textArea.setText(model.getText());
        textArea.setCaretPosition(Math.min(start, model.getText().length()));
        updatingFromModel = false;

        updateUndoRedo();
    }

    private void onPaste() {
        try {
            Clipboard cb = Toolkit.getDefaultToolkit().getSystemClipboard();
            String text = (String) cb.getData(DataFlavor.stringFlavor);
            if (text == null || text.isEmpty()) return;
            int pos = textArea.getCaretPosition();

            // updatingFromModel=true: DocumentListener bu degisikligi
            // tekrar history'ye kaydetmesin
            updatingFromModel = true;
            PasteCommand cmd = new PasteCommand(model, text, pos);
            history.executeCommand(cmd);
            // Observer (onDocumentChanged) textArea'yi zaten gunceller
            textArea.setText(model.getText());
            textArea.setCaretPosition(Math.min(pos + text.length(), model.getText().length()));
            updatingFromModel = false;

            updateUndoRedo();
        } catch (Exception ignored) {}
    }

    // ── Find Dialog ──────────────────────────────────────────────
    private void openFindDialog() {
        FindDialog dlg = new FindDialog(this, model, history, textArea, searchContext);
        dlg.setVisible(true);
    }

    // ── Word Count ───────────────────────────────────────────────
    private void showWordCount() {
        WordCountResult r = WordCountService.count(model.getText());
        JOptionPane.showMessageDialog(this, r.toString(),
                "Kelime Sayısı", JOptionPane.INFORMATION_MESSAGE);
    }

    // ── Yardımcı güncellemeler ───────────────────────────────────
    private void updateStatusBar() {
        try {
            int caretPos = textArea.getCaretPosition();
            int line  = textArea.getLineOfOffset(caretPos) + 1;
            int col   = caretPos - textArea.getLineStartOffset(line - 1) + 1;
            WordCountResult wc = WordCountService.count(model.getText());
            statusLabel.setText(String.format(
                    "  Satır: %d   Sütun: %d   |   Kelime: %d   Karakter: %d",
                    line, col, wc.getWords(), wc.getChars()));
        } catch (Exception ignored) {}
    }

    private void updateUndoRedo() {
        undoItem.setEnabled(history.canUndo());
        redoItem.setEnabled(history.canRedo());
        String desc = history.peekUndoDescription();
        undoItem.setText(desc.isEmpty() ? "Geri Al" : "Geri Al: " + desc);
    }
}