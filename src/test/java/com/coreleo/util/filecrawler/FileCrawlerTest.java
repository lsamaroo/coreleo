package com.coreleo.util.filecrawler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileCrawlerTest {

    @TempDir
    Path root;

    @BeforeEach
    void buildTree() throws Exception {
        Files.writeString(this.root.resolve("a.txt"), "a");
        Files.writeString(this.root.resolve("b.log"), "b");
        Files.createDirectories(this.root.resolve("sub/deeper"));
        Files.writeString(this.root.resolve("sub/c.txt"), "c");
        Files.writeString(this.root.resolve("sub/deeper/d.txt"), "d");
        Files.writeString(this.root.resolve("sub/deeper/e.log"), "e");
    }

    private static Set<String> names(final Iterable<File> files) {
        final Set<String> names = new TreeSet<>();
        files.forEach(f -> names.add(f.getName()));
        return names;
    }

    @Test
    void collectsEveryFileUnderTheRoot() throws Exception {
        final ConcurrentLinkedQueue<File> found = new ConcurrentLinkedQueue<>();
        FileCrawler.crawl(this.root.toFile(), null, found, 3);
        assertEquals(Set.of("a.txt", "b.log", "c.txt", "d.txt", "e.log"), names(found));
    }

    @Test
    void appliesTheFilterToFilesAndKeepsDirectories() throws Exception {
        final ConcurrentLinkedQueue<File> found = new ConcurrentLinkedQueue<>();
        FileCrawler.crawl(this.root.toFile(), f -> f.isDirectory() || f.getName().endsWith(".txt"), found, 2);
        assertEquals(Set.of("a.txt", "c.txt", "d.txt"), names(found));
    }

    @Test
    void runsAnActionOnEachFileAsItIsFound() throws Exception {
        final Set<String> seen = ConcurrentHashMap.newKeySet();
        FileCrawler.crawl(this.root.toFile(), null, 2, 0, file -> seen.add(file.getName()), 2, 0, 2);
        assertEquals(Set.of("a.txt", "b.log", "c.txt", "d.txt", "e.log"), seen);
    }

    @Test
    void throttlingStillFinishes() throws Exception {
        final Set<String> seen = ConcurrentHashMap.newKeySet();
        FileCrawler.crawl(this.root.toFile(), f -> f.isDirectory() || f.getName().endsWith(".log"), 1, 5,
                file -> seen.add(file.getName()), 1, 5, 10);
        assertEquals(Set.of("b.log", "e.log"), seen);
    }

    @Test
    void actionListsRunEveryAction() {
        final CrawlActionList list = new CrawlActionList();
        final StringBuilder log = new StringBuilder();
        list.addAction(file -> log.append("1:").append(file.getName()).append(' '));
        list.addAction(file -> log.append("2:").append(file.getName()));
        list.doAction(new File("x.txt"));
        assertEquals("1:x.txt 2:x.txt", log.toString());
        new CrawlActionList().doAction(new File("none"));
        assertTrue(log.length() > 0);
    }
}
