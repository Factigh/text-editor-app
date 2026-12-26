package texteditor.model;

/**
 * Kelime sayacı sonucunu taşıyan veri sınıfı.
 */
public class WordCountResult {

    private final int words;
    private final int lines;
    private final int chars;

    public WordCountResult(int words, int lines, int chars) {
        this.words = words;
        this.lines = lines;
        this.chars = chars;
    }

    public int getWords() { return words; }
    public int getLines() { return lines; }
    public int getChars() { return chars; }

    @Override
    public String toString() {
        return "Kelime: " + words + "   Satır: " + lines + "   Karakter: " + chars;
    }
}
