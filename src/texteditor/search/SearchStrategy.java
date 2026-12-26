package texteditor.search;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Strategy (interface)
 * Farklı arama algoritmaları bu arayüzü implement eder.
 */
public interface SearchStrategy {
    /**
     * Metindeki tüm eşleşmelerin başlangıç indekslerini döner.
     */
    List<Integer> findAll(String text, String query);
    String getName();

    /**
     * Eşleşmelerin [başlangıç, bitiş) aralıklarını döner.
     * Varsayılan: eşleşme uzunluğu aranan metnin uzunluğudur (Plain ve CaseInsensitive için doğru).
     * Eşleşme uzunluğu değişebilen stratejiler (Regex) bunu override eder.
     */
    default List<int[]> findRanges(String text, String query) {
        List<int[]> ranges = new ArrayList<>();
        for (int start : findAll(text, query)) {
            ranges.add(new int[]{start, start + query.length()});
        }
        return ranges;
    }
}
