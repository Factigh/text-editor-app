package texteditor.iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * PATTERN: Iterator
 * Belgedeki satırlar üzerinde sırayla gezinmeyi sağlar.
 */
public class LineIterator implements Iterator<String> {

    private final String[] lines;
    private int cursor = 0;//Dizide o an hangi satırda olduğumuzu takip eden imleç.0 dan başlar.

    public LineIterator(String text) {
        this.lines = text.isEmpty() ? new String[0] : text.split("\n", -1);
    }

    @Override
    public boolean hasNext() {
        return cursor < lines.length;
    }

    @Override
    public String next() {
        if (!hasNext()) throw new NoSuchElementException();
        return lines[cursor++];
    }
}
