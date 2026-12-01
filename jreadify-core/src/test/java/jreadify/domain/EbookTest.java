package jreadify.domain;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EbookTest {

    @Test
    void shouldIdentifyOnlyLastChapterCorrectly() {
        var c1 = new Chapter("Cap 1", "<h1>Cap 1</h1>");
        var c2 = new Chapter("Cap 2", "<h1>Cap 2</h1>");
        var ebook = new Ebook(EbookFormat.PDF, Path.of("book.pdf"), List.of(c1, c2));

        assertFalse(ebook.isLastChapter(c1));
        assertTrue(ebook.isLastChapter(c2));
    }

    @Test
    void shouldHandleEmptyOrNullChaptersDefensively() {
        var c1 = new Chapter("Cap 1", "<h1>Cap 1</h1>");
        var emptyEbook = new Ebook(EbookFormat.PDF, Path.of("book.pdf"), Collections.emptyList());
        var nullChaptersEbook = new Ebook(EbookFormat.PDF, Path.of("book.pdf"), null);

        assertFalse(emptyEbook.isLastChapter(c1));
        assertFalse(nullChaptersEbook.isLastChapter(c1));
        assertFalse(emptyEbook.isLastChapter(null));
        assertTrue(nullChaptersEbook.chapters().isEmpty());
    }

    @Test
    void shouldEnforceUnmodifiableChaptersAndDefensiveCopy() {
        var c1 = new Chapter("Cap 1", "<p>1</p>");
        var c2 = new Chapter("Cap 2", "<p>2</p>");
        List<Chapter> originalMutableList = new ArrayList<>();
        originalMutableList.add(c1);

        var ebook = new Ebook(EbookFormat.EPUB, Path.of("out.epub"), originalMutableList);

        // Mutating original list must not affect Ebook
        originalMutableList.add(c2);
        assertEquals(1, ebook.chapters().size());

        // Attempting to mutate Ebook's chapter list must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> ebook.chapters().add(c2));
        assertThrows(UnsupportedOperationException.class, () -> ebook.chapters().clear());
    }

    @Test
    void shouldRejectNullFormatOrOutputPath() {
        assertThrows(NullPointerException.class,
                () -> new Ebook(null, Path.of("book.pdf"), List.of()));
        assertThrows(NullPointerException.class,
                () -> new Ebook(EbookFormat.PDF, null, List.of()));
    }
}
