package br.com.cognitio.estatisticas;

import jreadify.domain.EbookFormat;
import jreadify.plugin.AfterGeneratePlugin;
import jreadify.plugin.ReadOnlyChapter;
import jreadify.plugin.ReadOnlyEbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsCalculatorTest {

    @Test
    void shouldNormalizeAccentsPunctuationCaseAndIgnoreBlankWords() {
        ReadOnlyChapter ch1 = stubChapter("Cap 1", "<h1>Orientação, orientação!</h1><p>Código sólido.</p>");
        ReadOnlyChapter ch2 = stubChapter("Cap 2", "");
        ReadOnlyEbook ebook = new ReadOnlyEbook() {
            @Override
            public EbookFormat format() {
                return EbookFormat.PDF;
            }

            @Override
            public Path outputFileDir() {
                return Path.of("book.pdf");
            }

            @Override
            public List<? extends ReadOnlyChapter> chapters() {
                return List.of(ch1, ch2);
            }
        };

        PrintStream originalOut = System.out;
        var buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            new StatisticsCalculator().afterGenerate(ebook);
        } finally {
            System.setOut(originalOut);
        }

        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("CODIGO: 1"));
        assertTrue(output.contains("ORIENTACAO: 2"));
        assertTrue(output.contains("SOLIDO: 1"));
        assertFalse(output.contains(": 1\n") && output.startsWith(":"));
    }

    @Test
    void shouldBeDiscoverableViaServiceLoader() {
        boolean found = ServiceLoader.load(AfterGeneratePlugin.class)
                .stream()
                .map(ServiceLoader.Provider::type)
                .anyMatch(StatisticsCalculator.class::equals);

        assertTrue(found);
    }

    private ReadOnlyChapter stubChapter(String title, String html) {
        return new ReadOnlyChapter() {
            @Override
            public String getTitle() {
                return title;
            }

            @Override
            public String getHtmlContent() {
                return html;
            }
        };
    }
}
