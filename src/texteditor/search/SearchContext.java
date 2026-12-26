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

    public List<Integer> search(String text, String query) {
        return strategy.findAll(text, query);
    }

    public String getCurrentStrategyName() {
        return strategy.getName();
    }
}
