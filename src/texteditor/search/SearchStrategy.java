package texteditor.search;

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
}
