package com.coreleo.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.coreleo.SimpleException;

@SuppressWarnings("deprecation")
class IOUtilTest {

    @TempDir
    Path folder;

    @Test
    void closesQuietly() {
        IOUtil.close(null);
        final AtomicBoolean closed = new AtomicBoolean();
        IOUtil.close(() -> closed.set(true));
        assertTrue(closed.get());
        IOUtil.close(() -> {
            throw new IOException("boom");
        });
    }

    @Test
    void createsFilesAndParents() {
        final File file = this.folder.resolve("a/b/c.txt").toFile();
        assertTrue(IOUtil.createFile(file));
        assertTrue(file.isFile());
        assertTrue(IOUtil.createFile(file), "an existing file is fine");
    }

    @Test
    void createFileReportsFailure() throws Exception {
        final File blocker = Files.createFile(this.folder.resolve("blocker")).toFile();
        // the parent "directory" is really a file, so the file cannot be created
        assertFalse(IOUtil.createFile(new File(blocker, "child.txt")));
    }

    @Test
    void movesAndRenames() throws Exception {
        final File file = Files.writeString(this.folder.resolve("one.txt"), "x").toFile();
        final File target = Files.createDirectory(this.folder.resolve("dir")).toFile();
        assertTrue(IOUtil.moveFile(file, target.getPath()));
        final File moved = new File(target, "one.txt");
        assertTrue(moved.isFile());

        assertTrue(IOUtil.renameFile(moved, "two.txt"));
        final File renamed = new File(target, "two.txt");
        assertTrue(renamed.isFile());

        final File other = new File(target, "three.txt");
        assertTrue(IOUtil.renameFile(renamed, other));
        assertFalse(IOUtil.renameFile((File) null, other));
        assertFalse(IOUtil.renameFile(other, (File) null));
        assertFalse(IOUtil.renameFile(new File(target, "missing.txt"), other));
    }

    @Test
    void renameWithoutAParentUsesTheName() {
        // no parent folder: the destination is relative to the working directory, and the source is missing
        assertFalse(IOUtil.renameFile(new File("no-such-file-for-coreleo-test"), "other-name"));
    }

    @Test
    void copiesFilesToStreams() throws Exception {
        final byte[] big = new byte[10_000];
        for (int i = 0; i < big.length; i++) {
            big[i] = (byte) i;
        }
        final File file = Files.write(this.folder.resolve("big.bin"), big).toFile();
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtil.outputFileToStream(file, out);
        assertArrayEquals(big, out.toByteArray());

        final ByteArrayOutputStream small = new ByteArrayOutputStream();
        IOUtil.outputFileToStream(file, small, 1);
        assertArrayEquals(big, small.toByteArray());

        final ByteArrayOutputStream legacy = new ByteArrayOutputStream();
        IOUtil.outputFile(file, legacy);
        assertArrayEquals(big, legacy.toByteArray());
        final ByteArrayOutputStream legacySized = new ByteArrayOutputStream();
        IOUtil.outputFile(file, legacySized, 2);
        assertArrayEquals(big, legacySized.toByteArray());

        assertThrows(IOException.class, () -> IOUtil.outputFileToStream(new File(this.folder.toFile(), "none"), out));
        final OutputStream failing = new OutputStream() {
            @Override
            public void write(final int b) throws IOException {
                throw new IOException("closed");
            }
        };
        assertThrows(IOException.class, () -> IOUtil.outputFileToStream(file, failing));
    }

    @Test
    void writesStringsToFiles() throws Exception {
        final Path file = this.folder.resolve("out.txt");
        assertTrue(IOUtil.writeToFile("hello", file.toString()));
        assertEquals("hello", Files.readString(file, StandardCharsets.UTF_8));
        assertThrows(SimpleException.class,
                () -> IOUtil.writeToFile("x", this.folder.resolve("no-folder/out.txt").toString()));
    }

    @Test
    void findsClasspathFilesAndProperties() {
        final File logback = IOUtil.getFile("com/coreleo/util/IOUtil.class", IOUtilTest.class);
        assertTrue(logback.isFile());
        assertThrows(SimpleException.class, () -> IOUtil.getFile("no/such/file.txt", IOUtilTest.class));
        assertThrows(SimpleException.class, () -> IOUtil.getProperties("/no/such.properties", IOUtilTest.class));
    }

    @Test
    void filtersFilesAndDirectories() throws Exception {
        final File dir = Files.createDirectory(this.folder.resolve("sub")).toFile();
        final File file = Files.createFile(this.folder.resolve("f.txt")).toFile();
        final File root = this.folder.toFile();

        assertTrue(new IOUtil.DirectoriesOnlyFileFilter().accept(dir));
        assertFalse(new IOUtil.DirectoriesOnlyFileFilter().accept(file));
        assertTrue(new IOUtil.FilesOnlyFileFilter().accept(file));
        assertFalse(new IOUtil.FilesOnlyFileFilter().accept(dir));
        assertTrue(new IOUtil.DirectoriesOnlyFilenameFilter().accept(root, "sub"));
        assertFalse(new IOUtil.DirectoriesOnlyFilenameFilter().accept(root, "f.txt"));
        assertTrue(new IOUtil.FilesOnlyFilenameFilter().accept(root, "f.txt"));
        assertFalse(new IOUtil.FilesOnlyFilenameFilter().accept(root, "sub"));
        assertNotNull(root.listFiles(new IOUtil.FilesOnlyFileFilter()));
        assertEquals(1, root.listFiles(new IOUtil.FilesOnlyFileFilter()).length);
    }
}
