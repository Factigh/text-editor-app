package texteditor.iterator;

import texteditor.model.WordCountResult;
import java.util.Iterator;

/**
 * PATTERN: Iterator kullanımı
 * LineIterator ve WordIterator kullanarak kelime/satır/karakter sayar.
 */
public class WordCountService {

    public static WordCountResult count(String text) {
        int words = 0;
        int lines = 0;
        int chars = text.length();

        Iterator<String> wordIter = new WordIterator(text);
        while (wordIter.hasNext()) {
            wordIter.next(); words++; }

        Iterator<String> lineIter = new LineIterator(text);
        while (lineIter.hasNext()) { 
            lineIter.next(); lines++; }

        return new WordCountResult(words, lines, chars);
    }
}
