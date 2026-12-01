package jreadify.domain;

import jreadify.plugin.ReadOnlyEbook;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EbookTest {

    @Test
    void shouldIdentifyOnlyLastChapterCorrectly() {
        var c1 = createChapter("Cap 1", "<h1>Cap 1</h1>");
        var c2 = createChapter("Cap 2", "<h1>Cap 2</h1>");
        var ebook = new Ebook(EbookFormat.PDF, Path.of("book.pdf"), List.of(c1, c2));

        assertFalse(ebook.isLastChapter(c1));
        assertTrue(ebook.isLastChapter(c2));
    }

    @Test
    void shouldHandleEmptyOrNullChaptersDefensively() {
        var c1 = createChapter("Cap 1", "<h1>Cap 1</h1>");
        var emptyEbook = new Ebook(EbookFormat.PDF, Path.of("book.pdf"), Collections.emptyList());
        var nullChaptersEbook = new Ebook(EbookFormat.PDF, Path.of("book.pdf"), null);

        assertFalse(emptyEbook.isLastChapter(c1));
        assertFalse(nullChaptersEbook.isLastChapter(c1));
        assertFalse(emptyEbook.isLastChapter(null));
    }

    @Test
    void shouldExposeReadOnlyContract() {
        var c1 = createChapter("Introdução", "<p>Texto</p>");
        ReadOnlyEbook readOnlyEbook = new Ebook(EbookFormat.EPUB, Path.of("out.epub"), List.of(c1));

        assertEquals(EbookFormat.EPUB, readOnlyEbook.format());
        assertEquals(1, readOnlyEbook.chapters().size());
        assertEquals("Introdução", readOnlyEbook.chapters().get(0).getTitle());
    }

    private Chapter createChapter(String title, String html) {
        var chapter = new Chapter();
        chapter.setTitle(title);
        chapter.setHtmlContent(html);
        return chapter;
    }
}
