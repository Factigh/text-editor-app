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

    // ── findRanges: eşleşmenin gerçek [başlangıç, bitiş) aralığı ──

    @Test
    public void plainSearch_findRanges_usesQueryLength() {
        List<int[]> ranges = new PlainSearch().findRanges("cat and catfish", "cat");
        assertEquals(2, ranges.size());
        assertArrayEquals(new int[]{0, 3},  ranges.get(0));
        assertArrayEquals(new int[]{8, 11}, ranges.get(1));
    }

    @Test
    public void caseInsensitiveSearch_findRanges_usesQueryLength() {
        List<int[]> ranges = new CaseInsensitiveSearch().findRanges("Hello hello", "hello");
        assertEquals(2, ranges.size());
        assertArrayEquals(new int[]{0, 5},  ranges.get(0));
        assertArrayEquals(new int[]{6, 11}, ranges.get(1));
    }

    @Test
    public void regexSearch_findRanges_returnsRealMatchLength() {
        // "\\d+" ifadesi 3 karakter ama eşleşmeler 6 ve 1 karakter uzunluğunda
        List<int[]> ranges = new RegexSearch().findRanges("abc 123456 def 7", "\\d+");
        assertEquals(2, ranges.size());
        assertArrayEquals(new int[]{4, 10},  ranges.get(0));
        assertArrayEquals(new int[]{15, 16}, ranges.get(1));
    }

    @Test
    public void regexSearch_findRanges_invalidPattern_returnsEmptyList() {
        assertTrue(new RegexSearch().findRanges("test", "[gecersiz").isEmpty());
    }

    @Test
    public void searchContext_switchesStrategyAtRuntime() {
        SearchContext ctx = new SearchContext();
        assertTrue(ctx.getStrategy() instanceof PlainSearch);
        ctx.setStrategy(new RegexSearch());
        assertTrue(ctx.getStrategy() instanceof RegexSearch);
        assertEquals("Regex", ctx.getCurrentStrategyName());
        assertEquals(1, ctx.findRanges("a1b", "\\d").size());
    }
}
