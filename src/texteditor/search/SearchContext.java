package texteditor.search;
import java.util.List;
/**
 * PATTERN: Strategy (Context)
 * Hangi arama algoritmasının kullanılacağını yönetir.
 * Çalışma anında strateji değiştirilebilir.
 */
public class SearchContext {

    private SearchStrategy strategy = new PlainSearch(); // varsayılan

    public void setStrategy(SearchStrategy strategy) {
        this.strategy = strategy;
    }

    public SearchStrategy getStrategy() {
        return strategy;
    }

    public List<Integer> search(String text, String query) {
        return strategy.findAll(text, query);
    }

    /** Eşleşmelerin [başlangıç, bitiş) aralıkları. */
    public List<int[]> findRanges(String text, String query) {
        return strategy.findRanges(text, query);
    }

    public String getCurrentStrategyName() {
        return strategy.getName();
    }
}
