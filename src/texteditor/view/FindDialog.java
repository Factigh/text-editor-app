package texteditor.view;

import texteditor.search.SearchContext;
import texteditor.search.PlainSearch;
import texteditor.search.CaseInsensitiveSearch;
import texteditor.search.RegexSearch;
import texteditor.command.ReplaceCommand;
import texteditor.command.DeleteCommand;
import texteditor.command.TypeCommand;
import texteditor.model.DocumentModel;
import texteditor.history.CommandHistory;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import java.awt.*;
import java.util.List;

/**
 * Find & Replace diyaloğu.
 * PATTERN: Strategy — radio button ile arama algoritması seçilir.
 */
public class FindDialog extends JDialog {

    private final SearchContext  searchContext;
    private final DocumentModel  model;
    private final CommandHistory history;
    private final JTextArea      textArea;

    private JTextField  findField;
    private JTextField  replaceField;
    private JRadioButton plainBtn;
    private JRadioButton caseBtn;
    private JRadioButton regexBtn;

    private List<Integer> lastResults;
    private int           resultIndex = 0;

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

        // Strategy seçim paneli
        JPanel strategyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        strategyPanel.setBorder(new TitledBorder("Arama Modu"));
        ButtonGroup bg = new ButtonGroup();
        plainBtn = new JRadioButton("Duyarlı", true);
        caseBtn  = new JRadioButton("Duyarsız");
        regexBtn = new JRadioButton("Regex");
        bg.add(plainBtn); bg.add(caseBtn); bg.add(regexBtn);
        strategyPanel.add(plainBtn);
        strategyPanel.add(caseBtn);
        strategyPanel.add(regexBtn);
        add(strategyPanel, BorderLayout.CENTER);

        // Radio button değişince strateji değişir (Strategy pattern)
        plainBtn.addActionListener(e -> searchContext.setStrategy(new PlainSearch()));
        caseBtn.addActionListener(e  -> searchContext.setStrategy(new CaseInsensitiveSearch()));
        regexBtn.addActionListener(e -> searchContext.setStrategy(new RegexSearch()));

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

    private void onFind() {
        resultIndex = 0;
        lastResults = searchContext.search(model.getText(), findField.getText());
        if (lastResults.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Bulunamadı.", "Arama", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        highlightResult(lastResults.get(0));
        setTitle("Bul / Değiştir  [" + lastResults.size() + " sonuç]");
    }

    private void onFindNext() {
        if (lastResults == null || lastResults.isEmpty()) { onFind(); return; }
        resultIndex = (resultIndex + 1) % lastResults.size();
        highlightResult(lastResults.get(resultIndex));
    }

    private void highlightResult(int start) {
        int len = findField.getText().length();
        textArea.setCaretPosition(start);
        textArea.select(start, start + len);
        textArea.requestFocus();
        // Sarı highlight
        Highlighter h = textArea.getHighlighter();
        h.removeAllHighlights();
        try {
            h.addHighlight(start, start + len,
                    new DefaultHighlighter.DefaultHighlightPainter(Color.YELLOW));
        } catch (Exception ignored) {}
    }

    /**
     * Sadece şu an seçili (bulunan) TEK eşleşmeyi değiştirir.
     * Önce Bul yapılmamışsa önce Bul çalıştırır.
     */
    private void onReplace() {
        String target      = findField.getText();
        String replacement = replaceField.getText();
        if (target.isEmpty()) return;

        // Henüz arama yapılmamışsa önce bul
        if (lastResults == null || lastResults.isEmpty()) {
            onFind();
            return;
        }

        // Geçerli eşleşme indeksini al
        int start = lastResults.get(resultIndex);
        int end   = start + target.length();

        // Sadece bu tek konumdaki metni sil + yeni metni ekle (2 Command)
        // Böylece Undo da düzgün çalışır
        String snapshot = model.getText();
        StringBuilder sb = new StringBuilder(snapshot);
        sb.replace(start, end, replacement);

        // Undo için CommandHistory'ye tek bir snapshot'lı komut ekle
        final String before = snapshot;
        final String after  = sb.toString();
        history.executeCommand(new texteditor.command.Command() {
            @Override public void execute() { model.setText(after); }
            @Override public void undo()    { model.setText(before); }
            @Override public String getDescription() {
                return "Değiştir: \"" + target + "\" → \"" + replacement + "\"";
            }
        });

        // textArea'yı güncelle
        textArea.setText(model.getText());

        // Sonuç listesini yenile (metin değişti, indeksler kaydı)
        lastResults = searchContext.search(model.getText(), target);
        setTitle("Bul / Değiştir  [" + lastResults.size() + " sonuç]");

        if (!lastResults.isEmpty()) {
            // Aynı konumda (veya kaydıysa sonrakinde) devam et
            resultIndex = Math.min(resultIndex, lastResults.size() - 1);
            highlightResult(lastResults.get(resultIndex));
        } else {
            textArea.getHighlighter().removeAllHighlights();
            setTitle("Bul / Değiştir");
        }
    }

    /**
     * Tüm eşleşmeleri tek seferde değiştirir.
     */
    private void onReplaceAll() {
        String target      = findField.getText();
        String replacement = replaceField.getText();
        if (target.isEmpty()) return;

        List<Integer> all = searchContext.search(model.getText(), target);
        if (all.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Değiştirilecek eşleşme bulunamadı.",
                    "Tümünü Değiştir", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // ReplaceCommand tüm eşleşmeleri değiştirir — burada doğru kullanım yeri
        ReplaceCommand cmd = new ReplaceCommand(model, target, replacement);
        history.executeCommand(cmd);
        textArea.setText(model.getText());
        textArea.getHighlighter().removeAllHighlights();

        lastResults = null;
        resultIndex = 0;
        setTitle("Bul / Değiştir  [" + all.size() + " eşleşme değiştirildi]");

        JOptionPane.showMessageDialog(this,
                all.size() + " eşleşme değiştirildi.",
                "Tümünü Değiştir", JOptionPane.INFORMATION_MESSAGE);
    }
}