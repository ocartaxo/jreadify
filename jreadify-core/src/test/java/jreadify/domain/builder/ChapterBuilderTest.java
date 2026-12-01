package jreadify.domain.builder;

import jreadify.domain.Chapter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChapterBuilderTest {

    @Test
    void shouldBuildImmutableChapterFluently() {
        Chapter chapter = new ChapterBuilder()
                .withTitle("Imutabilidade em Java 17")
                .withHtmlContent("<h1>Imutabilidade em Java 17</h1><p>Records!</p>")
                .build();

        assertEquals("Imutabilidade em Java 17", chapter.title());
        assertEquals("<h1>Imutabilidade em Java 17</h1><p>Records!</p>", chapter.htmlContent());
    }

    @Test
    void shouldDefaultToEmptyStringsWhenUnsetOrNull() {
        Chapter defaultChapter = new ChapterBuilder().build();
        assertEquals("", defaultChapter.title());
        assertEquals("", defaultChapter.htmlContent());

        Chapter nullSafeChapter = new ChapterBuilder()
                .withTitle(null)
                .withHtmlContent(null)
                .build();
        assertEquals("", nullSafeChapter.title());
        assertEquals("", nullSafeChapter.htmlContent());
    }
}
