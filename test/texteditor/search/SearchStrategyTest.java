package texteditor.search;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class SearchStrategyTest {

    @Test
    public void plainSearch_findsAllExactMatches() {
        SearchStrategy strategy = new PlainSearch();
        List<Integer> results = strategy.findAll("cat and catfish and catalog", "cat");
        assertEquals(3, results.size());
        assertEquals(Integer.valueOf(0),  results.get(0));
        assertEquals(Integer.valueOf(8),  results.get(1));
        assertEquals(Integer.valueOf(20), results.get(2));
    }

    @Test
    public void plainSearch_isCaseSensitive() {
        SearchStrategy strategy = new PlainSearch();
        List<Integer> results = strategy.findAll("Hello hello HELLO", "hello");
        assertEquals(1, results.size());
        assertEquals(Integer.valueOf(6), results.get(0));
    }

    @Test
    public void plainSearch_emptyQuery_returnsEmptyList() {
        SearchStrategy strategy = new PlainSearch();
        List<Integer> results = strategy.findAll("herhangi bir metin", "");
        assertTrue(results.isEmpty());
    }

    @Test
    public void caseInsensitiveSearch_ignoresCase() {
        SearchStrategy strategy = new CaseInsensitiveSearch();
        List<Integer> results = strategy.findAll("Hello hello HELLO", "hello");
        assertEquals(3, results.size());
    }

    @Test
    public void caseInsensitiveSearch_noMatch_returnsEmptyList() {
        SearchStrategy strategy = new CaseInsensitiveSearch();
        List<Integer> results = strategy.findAll("Java programlama", "python");
        assertTrue(results.isEmpty());
    }

    @Test
    public void regexSearch_findsPatternMatches() {
        SearchStrategy strategy = new RegexSearch();
        List<Integer> results = strategy.findAll("abc 123 def 456", "\\d+");
        assertEquals(2, results.size());
        assertEquals(Integer.valueOf(4),  results.get(0));
        assertEquals(Integer.valueOf(12), results.get(1));
    }

    @Test
    public void regexSearch_invalidPattern_returnsEmptyList() {
        SearchStrategy strategy = new RegexSearch();
        List<Integer> results = strategy.findAll("test metni", "[gecersiz");
        assertTrue(results.isEmpty());
    }
}
