package texteditor.search;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Strategy - Büyük/küçük harf DUYARLI arama.
 */
public class PlainSearch implements SearchStrategy {

    @Override
    public List<Integer> findAll(String text, String query) {
        List<Integer> results = new ArrayList<>();
        if (query == null || query.isEmpty()) return results;
        int idx = 0;
        while ((idx = text.indexOf(query, idx)) != -1) {
            results.add(idx);
            idx++;
        }
        return results;
    }

    @Override
    public String getName() { return "Büyük/Küçük Harf Duyarlı"; }
}
