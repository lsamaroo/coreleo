package com.coreleo.util.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

class XMLReaderWriterTest {

    private static final XMLReaderWriter XML = XMLReaderWriter.getInstance();

    @TempDir
    Path folder;

    private File write(final String name, final String content) throws Exception {
        final Path file = this.folder.resolve(name);
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file.toFile();
    }

    @Test
    void isASingleton() {
        assertSame(XML, XMLReaderWriter.getInstance());
    }

    @Test
    void readsElementsByTagName() throws Exception {
        final File file = write("a.xml", "<root><item>one</item><item>two</item><other/></root>");
        final NodeList items = XML.getElementsByTagNameFromFile(file, "item", false);
        assertEquals(2, items.getLength());
        assertEquals("two", items.item(1).getTextContent());
    }

    @Test
    void returnsNullWhenTheFileCannotBeRead() throws Exception {
        assertNull(XML.getElementsByTagNameFromFile((File) null, "item", false));
        assertNull(XML.getElementsByTagNameFromFile(write("bad.xml", "<root><unclosed></root>"), "item", false));
        assertNull(XML.getElementsByTagNameFromFile(this.folder.resolve("missing.xml").toFile(), "item", false));
    }

    @Test
    void doesNotReadFilesThroughExternalEntities() throws Exception {
        final File secret = write("secret.txt", "TOP-SECRET-VALUE");
        final String xml = "<?xml version=\"1.0\"?>\n<!DOCTYPE root [<!ENTITY xxe SYSTEM \""
                + secret.toURI() + "\">]>\n<root><item>&xxe;</item></root>";
        final NodeList items = XML.getElementsByTagNameFromFile(write("xxe.xml", xml), "item", false);
        // the document either fails to load or loads without the file's content; it never exposes the secret
        if (items != null) {
            assertEquals(1, items.getLength());
            assertFalse(items.item(0).getTextContent().contains("TOP-SECRET-VALUE"));
        }
    }

    @Test
    void doesNotLoadExternalDtdsWhenNotValidating() throws Exception {
        final File dtd = write("evil.dtd", "<!ENTITY fromDtd \"LOADED\">");
        final String xml = "<?xml version=\"1.0\"?>\n<!DOCTYPE root SYSTEM \"" + dtd.toURI()
                + "\">\n<root><item>x</item></root>";
        final NodeList items = XML.getElementsByTagNameFromFile(write("dtd.xml", xml), "item", false);
        assertNotNull(items);
        assertEquals("x", items.item(0).getTextContent());
    }

    @Test
    void writesAndClosesTheFile() throws Exception {
        final XMLDocument doc = document -> {
            final Element root = document.createElement("root");
            final Element child = document.createElement("child");
            child.setTextContent("hello");
            root.appendChild(child);
            document.appendChild(root);
        };
        final File target = this.folder.resolve("out.xml").toFile();
        assertTrue(XML.writeXMLToFile(doc, target));
        final NodeList children = XML.getElementsByTagNameFromFile(target, "child", false);
        assertEquals("hello", children.item(0).getTextContent());
        // an open stream would stop Windows from deleting the file
        assertTrue(target.delete());
    }

    @Test
    void reportsWriteFailures() {
        final XMLDocument failing = (Document document) -> {
            throw new IllegalStateException("cannot generate");
        };
        assertFalse(XML.writeXMLToFile(failing, (File) null));
        assertFalse(XML.writeXMLToFile(failing, this.folder.resolve("never.xml").toFile()));
        assertFalse(XML.writeXMLToFile(document -> document.appendChild(document.createElement("r")),
                this.folder.resolve("no-such-folder").resolve("out.xml").toFile()));
    }
}
