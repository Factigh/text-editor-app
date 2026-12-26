package texteditor.command;

import texteditor.model.DocumentModel;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Command
 * Bul ve değiştir işlemini temsil eder.
 * Değiştirilecek yerler, aktif arama stratejisinin (Strategy) bulduğu
 * [başlangıç, bitiş) aralıklarıdır; böylece Regex ve duyarsız modda da doğru çalışır.
 * Tek bir aralık verilirse "Değiştir", hepsi verilirse "Tümünü Değiştir" olur.
 */
public class ReplaceCommand implements Command {

    private final DocumentModel model;
    private final List<int[]> ranges;   // sıralı ve birbiriyle çakışmayan aralıklar
    private final String target;
    private final String replacement;
    private       String snapshot;

    public ReplaceCommand(DocumentModel model, List<int[]> matches,
                          String target, String replacement) {//Constructor
        this.model = model;
        this.ranges = removeOverlaps(matches);
        this.target = target;
        this.replacement = replacement;
    }

    /** Birbirine girmiş eşleşmelerde (örn. "aaa" içinde "aa") sadece ilkini tutar. */
    private static List<int[]> removeOverlaps(List<int[]> matches) {
        List<int[]> result = new ArrayList<>();
        int lastEnd = 0;
        for (int[] m : matches) {
            if (m[0] >= lastEnd) {
                result.add(m);
                lastEnd = m[1];
            }
        }
        return result;
    }

    /** Gerçekte kaç yer değiştirileceği. */
    public int getCount() {
        return ranges.size();
    }

    @Override
    public void execute() {
        snapshot = model.getText();
        StringBuilder sb = new StringBuilder();
        int pos = 0;
        for (int[] r : ranges) {
            sb.append(snapshot, pos, r[0]).append(replacement);
            pos = r[1];
        }
        sb.append(snapshot, pos, snapshot.length());
        model.setText(sb.toString());
    }

    @Override
    public void undo() {
        model.setText(snapshot);
    }

    @Override
    public String getDescription() {
        return "Değiştirme: \"" + target + "\" → \"" + replacement + "\"";
    }
}
