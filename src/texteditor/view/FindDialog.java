package texteditor.view;

import texteditor.search.SearchContext;
import texteditor.search.SearchStrategy;
import texteditor.search.PlainSearch;
import texteditor.search.CaseInsensitiveSearch;
import texteditor.search.RegexSearch;
import texteditor.command.ReplaceCommand;
import texteditor.model.DocumentChangeEvent;
import texteditor.model.DocumentModel;
import texteditor.model.DocumentObserver;
import texteditor.history.CommandHistory;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import java.awt.*;
import java.util.Collections;
import java.util.List;

/**
 * Find & Replace diyaloğu.
 * PATTERN: Strategy — radio button ile arama algoritması seçilir.
 * PATTERN: Observer — Belge değişince eski arama sonuçları geçersiz olur;
 *                     diyalog modeli dinleyerek bunu kendisi fark eder.
 */
public class FindDialog extends JDialog implements DocumentObserver {

    private final SearchContext  searchContext;
    private final DocumentModel  model;
    private final CommandHistory history;
    private final JTextArea      textArea;

    private JTextField  findField;
    private JTextField  replaceField;
    private JRadioButton plainBtn;
    private JRadioButton caseBtn;
    private JRadioButton regexBtn;

    private List<int[]> lastRanges;      // son aramanın [başlangıç, bitiş) aralıkları (null: geçersiz)
    private String      lastQuery;       // lastRanges hangi metinle bulundu
    private int         resultIndex = 0;

    public FindDialog(JFrame parent, DocumentModel model,
                      CommandHistory history, JTextArea textArea,
                      SearchContext searchContext) {
        super(parent, "Bul / Değiştir", false);
        this.model         = model;
        this.history       = history;
        this.textArea      = textArea;
        this.searchContext = searchContext;
        initUI();
        pack();
        setLocationRelativeTo(parent);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        model.addObserver(this); // Observer kaydı
    }

    @Override
    public void dispose() {
        model.removeObserver(this); // Kapanan diyalog modeli dinlemeyi bırakır
        super.dispose();
    }

    /** Belge değişti (yazıldı, geri alındı, dosya açıldı): eski sonuç indeksleri artık geçersiz. */
    @Override
    public void onDocumentChanged(DocumentChangeEvent event) {
        if (event.getType() == DocumentChangeEvent.Type.SAVED) return; // metin değişmedi
        lastRanges  = null;
        resultIndex = 0;
        textArea.getHighlighter().removeAllHighlights();
        setTitle("Bul / Değiştir");
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));
        JPanel fields = new JPanel(new GridLayout(2, 2, 6, 6));
        fields.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        fields.add(new JLabel("Aranan:"));
        findField = new JTextField(20);
        fields.add(findField);
        fields.add(new JLabel("Değiştirilecek:"));
        replaceField = new JTextField(20);
        fields.add(replaceField);
        add(fields, BorderLayout.NORTH);

        // Strategy seçim paneli — seçili düğme, SearchContext'teki gerçek stratejiyi göstermeli
        JPanel strategyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        strategyPanel.setBorder(new TitledBorder("Arama Modu"));
        SearchStrategy current = searchContext.getStrategy();
        ButtonGroup bg = new ButtonGroup();
        plainBtn = new JRadioButton("Duyarlı",  current instanceof PlainSearch);
        caseBtn  = new JRadioButton("Duyarsız", current instanceof CaseInsensitiveSearch);
        regexBtn = new JRadioButton("Regex",    current instanceof RegexSearch);
        bg.add(plainBtn); bg.add(caseBtn); bg.add(regexBtn);
        strategyPanel.add(plainBtn);
        strategyPanel.add(caseBtn);
        strategyPanel.add(regexBtn);
        add(strategyPanel, BorderLayout.CENTER);

        // Radio button değişince strateji değişir (Strategy pattern)
        plainBtn.addActionListener(e -> changeStrategy(new PlainSearch()));
        caseBtn.addActionListener(e  -> changeStrategy(new CaseInsensitiveSearch()));
        regexBtn.addActionListener(e -> changeStrategy(new RegexSearch()));

        // Butonlar
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton findBtn    = new JButton("Bul");
        JButton findNextBtn= new JButton("Sonraki");
        JButton replaceBtn = new JButton("Değiştir");
        JButton replaceAllBtn = new JButton("Tümünü Değiştir");
        JButton closeBtn   = new JButton("Kapat");
        btnPanel.add(findBtn);
        btnPanel.add(findNextBtn);
        btnPanel.add(replaceBtn);
        btnPanel.add(replaceAllBtn);
        btnPanel.add(closeBtn);
        add(btnPanel, BorderLayout.SOUTH);

        findBtn.addActionListener(e -> onFind());
        findNextBtn.addActionListener(e -> onFindNext());
        replaceBtn.addActionListener(e -> onReplace());
        replaceAllBtn.addActionListener(e -> onReplaceAll());
        closeBtn.addActionListener(e -> {
            textArea.getHighlighter().removeAllHighlights();
            dispose();
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                textArea.getHighlighter().removeAllHighlights();
            }
        });
    }

    private void changeStrategy(SearchStrategy strategy) {
        searchContext.setStrategy(strategy);
        lastRanges = null; // eski sonuçlar başka stratejiyle bulundu
    }

    /** Son Bul sonucu hâlâ geçerli ve şu anki aranan metne ait mi? */
    private boolean hasValidResults() {
        return lastRanges != null && !lastRanges.isEmpty()
                && findField.getText().equals(lastQuery);
    }

    private void onFind() {
        resultIndex = 0;
        lastQuery   = findField.getText();
        lastRanges  = searchContext.findRanges(model.getText(), lastQuery);
        if (lastRanges.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bulunamadı.", "Arama", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        highlightResult(lastRanges.get(0));
        setTitle("Bul / Değiştir  [" + lastRanges.size() + " sonuç]");
    }

    private void onFindNext() {
        if (!hasValidResults()) { onFind(); return; }
        resultIndex = (resultIndex + 1) % lastRanges.size();
        highlightResult(lastRanges.get(resultIndex));
    }

    private void highlightResult(int[] range) {
        int start = range[0];
        int end   = range[1];
        textArea.setCaretPosition(start);
        textArea.select(start, end);
        textArea.requestFocus();
        // Sarı highlight
        Highlighter h = textArea.getHighlighter();
        h.removeAllHighlights();
        try {
            h.addHighlight(start, end,
                    new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW));
        } catch (Exception ignored) {}
    }

    /**
     * Sadece şu an seçili (bulunan) TEK eşleşmeyi değiştirir.
     * Geçerli bir Bul sonucu yoksa önce Bul çalıştırır.
     */
    private void onReplace() {
        String target      = findField.getText();
        String replacement = replaceField.getText();
        if (target.isEmpty()) return;

        // Henüz arama yapılmamışsa (ya da belge/aranan metin/mod değiştiyse) önce bul
        if (!hasValidResults()) {
            onFind();
            return;
        }

        // Geçerli eşleşmeyi, aktif stratejinin bulduğu gerçek aralıkla değiştir
        int[] match = lastRanges.get(resultIndex);
        history.executeCommand(new ReplaceCommand(
                model, Collections.singletonList(match), target, replacement));
        // Ekranı observer'lar güncelledi; bu diyalogun sonuç listesi de onDocumentChanged ile sıfırlandı.

        // Metin değişti: yeniden ara, değiştirilen yerin SONRAKİ eşleşmesinden devam et
        lastQuery  = target;
        lastRanges = searchContext.findRanges(model.getText(), target);
        if (lastRanges.isEmpty()) {
            textArea.getHighlighter().removeAllHighlights();
            setTitle("Bul / Değiştir");
            return;
        }
        int resumeAt = match[0] + replacement.length();
        resultIndex = 0; // sondan sonra başa dön
        for (int i = 0; i < lastRanges.size(); i++) {
            if (lastRanges.get(i)[0] >= resumeAt) { resultIndex = i; break; }
        }
        setTitle("Bul / Değiştir  [" + lastRanges.size() + " sonuç]");
        highlightResult(lastRanges.get(resultIndex));
    }

    /**
     * Tüm eşleşmeleri tek seferde değiştirir.
     */
    private void onReplaceAll() {
        String target      = findField.getText();
        String replacement = replaceField.getText();
        if (target.isEmpty()) return;

        List<int[]> all = searchContext.findRanges(model.getText(), target);
        if (all.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Değiştirilecek eşleşme bulunamadı.",
                    "Tümünü Değiştir", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Aktif stratejinin bulduğu aralıklar değiştirilir (Regex / duyarsız modda da doğru)
        ReplaceCommand cmd = new ReplaceCommand(model, all, target, replacement);
        history.executeCommand(cmd);
        // Ekranı observer'lar günceller; burada elle güncelleme yok.
        textArea.getHighlighter().removeAllHighlights();

        lastRanges  = null;
        resultIndex = 0;
        int count = cmd.getCount();
        setTitle("Bul / Değiştir  [" + count + " eşleşme değiştirildi]");

        JOptionPane.showMessageDialog(this,
                count + " eşleşme değiştirildi.",
                "Tümünü Değiştir", JOptionPane.INFORMATION_MESSAGE);
    }
}
