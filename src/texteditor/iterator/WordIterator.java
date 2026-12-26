package texteditor.iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * PATTERN: Iterator
 * Belgedeki kelimeler üzerinde sırayla gezinmeyi sağlar.
 */
public class WordIterator implements Iterator<String> {

    private final String[] words;
    private int cursor = 0;

    public WordIterator(String text) {
        String trimmed = text.trim();
        this.words = trimmed.isEmpty() ? new String[0] : trimmed.split("\\s+");
    }

    @Override
    public boolean hasNext() {
        return cursor < words.length;
    }

    @Override
    public String next() {
        if (!hasNext()) throw new NoSuchElementException();
        return words[cursor++];
    }
}
