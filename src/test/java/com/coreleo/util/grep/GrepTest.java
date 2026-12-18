package com.coreleo.util.grep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

class GrepTest {

    // Grep memory-maps files, which Windows keeps locked until GC, so @TempDir cannot delete them; target/ is cleaned by mvn clean
    Path folder;

    @BeforeEach
    void makeFolder() throws IOException {
        Files.createDirectories(Path.of("target"));
        this.folder = Files.createTempDirectory(Path.of("target"), "grep");
    }

    private File file(final String name, final String content) throws Exception {
        return Files.writeString(this.folder.resolve(name), content, StandardCharsets.ISO_8859_1).toFile();
    }

    @Test
    void findsMatchingLinesWithNeighbours() throws Exception {
        final File f = file("a.txt", "first\nsecond foo\nthird\nfourth foo\n");
        final Grep grep = new Grep();
        grep.addInputPattern("foo");
        final List<GrepMatch> matches = grep.search(f);
        assertEquals(2, matches.size());

        final GrepMatch first = matches.get(0);
        assertEquals("foo", first.getPattern());
        assertEquals(f.getPath(), first.getFilePath());
        assertEquals(2, first.getLineNumber());
        assertEquals("second foo\n", first.getLine());
        assertEquals("first\n", first.getPreviousLine());
        assertEquals("third\n", first.getNextLine());

        final GrepMatch last = matches.get(1);
        assertEquals(4, last.getLineNumber());
        assertNull(last.getNextLine());
        assertTrue(last.toString().contains("lineNumber=4"));
    }

    @Test
    void searchesForSeveralPatternsAtOnce() throws Exception {
        final File f = file("b.txt", "alpha\r\nbeta\r\ngamma\r\n");
        final Grep grep = new Grep();
        grep.addInputPattern("alpha");
        grep.addInputPattern("^g");
        final List<GrepMatch> matches = grep.search(f);
        assertEquals(2, matches.size());
        assertEquals("alpha", matches.get(0).getPattern());
        assertEquals("^g", matches.get(1).getPattern());
        assertEquals(3, matches.get(1).getLineNumber());
        assertEquals("alpha\r\n", matches.get(0).getLine());
    }

    @Test
    void noMatchesOrNoPatternsGiveAnEmptyList() throws Exception {
        final File f = file("c.txt", "one\ntwo\n");
        final Grep none = new Grep();
        assertTrue(none.search(f).isEmpty());
        final Grep miss = new Grep();
        miss.addInputPattern("zzz");
        assertTrue(miss.search(f).isEmpty());
    }

    @Test
    void badPatternsAreSkipped() throws Exception {
        final Grep grep = new Grep();
        final PrintStream saved = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try {
            grep.addInputPattern("(unclosed");
        } finally {
            System.setOut(saved);
        }
        assertTrue(grep.search(file("d.txt", "(unclosed\n")).isEmpty());
    }

    @Test
    void missingFilesThrow() {
        final Grep grep = new Grep();
        grep.addInputPattern("x");
        assertThrows(IOException.class, () -> grep.search(this.folder.resolve("missing.txt").toFile()));
    }

    @Test
    void mainPrintsMatchesAndUsage() throws Exception {
        final File f = file("e.txt", "needle here\nnothing\n");
        final PrintStream savedOut = System.out;
        final PrintStream savedErr = System.err;
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        final ByteArrayOutputStream err = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        System.setErr(new PrintStream(err));
        try {
            Grep.main(new String[] { "needle*" });
            Grep.main(new String[] { "*needle*", f.getPath() });
            Grep.main(new String[] { "*needle*", this.folder.resolve("missing.txt").toString() });
        } finally {
            System.setOut(savedOut);
            System.setErr(savedErr);
        }
        assertTrue(err.toString().contains("Usage"));
        assertTrue(out.toString().contains("needle here"));
        assertTrue(err.toString().contains("missing.txt"));
    }

    @Test
    void matchesOrderByFileThenLine() {
        final GrepMatch a2 = new GrepMatch("p", "a", 2, "x", null, null);
        final GrepMatch a5 = new GrepMatch("p", "a", 5, "x", null, null);
        final GrepMatch b1 = new GrepMatch("p", "b", 1, "x", null, null);
        final GrepMatch a2other = new GrepMatch("p", "a", 2, "y", null, null);
        assertTrue(a2.compareTo(b1) < 0);
        assertTrue(a5.compareTo(a2) > 0);
        assertTrue(a2.compareTo(a5) < 0);
        assertTrue(a2.compareTo(a2other) < 0);
        assertEquals(0, a2.compareTo(new GrepMatch("p", "a", 2, "x", null, null)));
        assertEquals(List.of(a2, a5, b1), List.copyOf(new TreeSet<>(List.of(b1, a5, a2))));
    }

    @Test
    void matchesAreEqualByFileLineAndText() {
        final GrepMatch m = new GrepMatch("p", "a", 2, "x", "prev", "next");
        assertEquals(m, m);
        assertEquals(m, new GrepMatch("other", "a", 2, "x", null, null));
        assertEquals(m.hashCode(), new GrepMatch("other", "a", 2, "x", null, null).hashCode());
        assertFalse(m.equals(null));
        assertFalse(m.equals("text"));
        assertNotEquals(m, new GrepMatch("p", "b", 2, "x", null, null));
        assertNotEquals(m, new GrepMatch("p", "a", 3, "x", null, null));
        assertNotEquals(m, new GrepMatch("p", "a", 2, "y", null, null));
        assertNotEquals(m, new GrepMatch("p", "a", 2, null, null, null));
        assertNotEquals(new GrepMatch("p", null, 2, "x", null, null), m);
        assertNotEquals(m, new GrepMatch("p", null, 2, "x", null, null));
        assertEquals(new GrepMatch("p", null, 2, null, null, null), new GrepMatch("q", null, 2, null, null, null));
        assertNotEquals(new GrepMatch("p", null, 2, null, null, null).hashCode(), m.hashCode());
    }
}
