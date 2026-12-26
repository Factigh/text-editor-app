package texteditor.command;

import org.junit.Before;
import org.junit.Test;
import texteditor.model.DocumentModel;
import texteditor.search.CaseInsensitiveSearch;
import texteditor.search.PlainSearch;
import texteditor.search.RegexSearch;
import texteditor.search.SearchContext;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ReplaceCommandTest {

    private DocumentModel model;
    private SearchContext ctx;

    @Before
    public void setUp() {
        model = new DocumentModel();
        ctx = new SearchContext();
    }

    private ReplaceCommand replaceAll(String target, String replacement) {
        List<int[]> matches = ctx.findRanges(model.getText(), target);
        return new ReplaceCommand(model, matches, target, replacement);
    }

    @Test
    public void plainMode_replacesAllExactMatches() {
        model.setText("foo bar foo");
        ReplaceCommand cmd = replaceAll("foo", "X");
        cmd.execute();
        assertEquals("X bar X", model.getText());
        assertEquals(2, cmd.getCount());
    }

    @Test
    public void caseInsensitiveMode_replacesAllRegardlessOfCase() {
        ctx.setStrategy(new CaseInsensitiveSearch());
        model.setText("Hello hello HELLO");
        ReplaceCommand cmd = replaceAll("hello", "X");
        cmd.execute();
        assertEquals("X X X", model.getText());
        assertEquals(3, cmd.getCount());
    }

    @Test
    public void regexMode_replacesWholeMatchNotQueryLength() {
        ctx.setStrategy(new RegexSearch());
        model.setText("abc 123456 def 7");
        ReplaceCommand cmd = replaceAll("\\d+", "X");
        cmd.execute();
        assertEquals("abc X def X", model.getText());
    }

    @Test
    public void singleRange_replacesOnlyThatMatch() {
        ctx.setStrategy(new RegexSearch());
        model.setText("abc 123456");
        List<int[]> matches = ctx.findRanges(model.getText(), "\\d+");
        new ReplaceCommand(model, Collections.singletonList(matches.get(0)), "\\d+", "X").execute();
        assertEquals("abc X", model.getText());
    }

    @Test
    public void undo_restoresOriginalText() {
        model.setText("foo bar foo");
        ReplaceCommand cmd = replaceAll("foo", "X");
        cmd.execute();
        cmd.undo();
        assertEquals("foo bar foo", model.getText());
    }

    @Test
    public void redoAfterUndo_appliesSameReplacement() {
        model.setText("foo bar foo");
        ReplaceCommand cmd = replaceAll("foo", "X");
        cmd.execute();
        cmd.undo();
        cmd.execute();
        assertEquals("X bar X", model.getText());
    }

    @Test
    public void overlappingMatches_areReplacedOnlyOnce() {
        // "aaa" içinde "aa" → [0,2] ve [1,3] çakışır, ikincisi atlanmalı
        model.setText("aaa");
        ReplaceCommand cmd = replaceAll("aa", "X");
        cmd.execute();
        assertEquals("Xa", model.getText());
        assertEquals(1, cmd.getCount());
    }

    @Test
    public void replacementContainingTarget_isNotReprocessed() {
        model.setText("a a");
        replaceAll("a", "aa").execute();
        assertEquals("aa aa", model.getText());
    }

    @Test
    public void noMatches_leavesTextUnchanged() {
        model.setText("merhaba");
        ReplaceCommand cmd = new ReplaceCommand(model, new PlainSearch().findRanges("merhaba", "xyz"), "xyz", "Q");
        cmd.execute();
        assertEquals("merhaba", model.getText());
        assertEquals(0, cmd.getCount());
    }

    @Test
    public void description_mentionsTargetAndReplacement() {
        ReplaceCommand cmd = new ReplaceCommand(model, Collections.<int[]>emptyList(), "a", "b");
        assertTrue(cmd.getDescription().contains("a"));
        assertTrue(cmd.getDescription().contains("b"));
    }
}
