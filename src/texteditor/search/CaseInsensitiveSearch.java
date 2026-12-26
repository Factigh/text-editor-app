package texteditor.search;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN: Strategy - Büyük/küçük harf DUYARSIZ arama.
 */
public class CaseInsensitiveSearch implements SearchStrategy {

    @Override
    public List<Integer> findAll(String text, String query) {
        List<Integer> results = new ArrayList<>();
        if (query == null || query.isEmpty()) return results;
        String lowerText  = text.toLowerCase();
        String lowerQuery = query.toLowerCase();
        int idx = 0;
        while ((idx = lowerText.indexOf(lowerQuery, idx)) != -1) {
            results.add(idx);
            idx++;
        }
        return results;
    }

    @Override
    public String getName() { return "Büyük/Küçük Harf Duyarsız"; }
}
