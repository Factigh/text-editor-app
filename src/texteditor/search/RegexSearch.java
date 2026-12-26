package texteditor.search;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * PATTERN: Strategy - Düzenli ifade (Regex) ile arama.
 */
public class RegexSearch implements SearchStrategy {

    @Override
    public List<Integer> findAll(String text, String query) {
        List<Integer> results = new ArrayList<>();
        if (query == null || query.isEmpty()) return results;
        try {
            Matcher m = Pattern.compile(query).matcher(text);
            while (m.find()) {
                results.add(m.start());
            }
        } catch (PatternSyntaxException e) {
            // Geçersiz regex → boş liste döndür
        }
        return results;
    }

    @Override
    public String getName() { return "Regex"; }
}
