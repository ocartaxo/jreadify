package br.com.cognitio.estatisticas;

import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;
import jreadify.plugin.Plugins;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsCalculatorTest {

    @Test
    void shouldNormalizeAccentsPunctuationCaseAndIgnoreBlankWords() {
        var ch1 = new Chapter("Cap 1", "<h1>Orientação, orientação!</h1><p>Código sólido.</p>");
        var ch2 = new Chapter("Cap 2", "");
        var ebook = new Ebook(EbookFormat.PDF, Path.of("book.pdf"), List.of(ch1, ch2));

        String output = captureStdout(() -> new StatisticsCalculator().afterGenerate(ebook));

        assertTrue(output.contains("CODIGO: 1"));
        assertTrue(output.contains("ORIENTACAO: 2"));
        assertTrue(output.contains("SOLIDO: 1"));
        assertFalse(output.startsWith(":"));
    }

    @Test
    void shouldBeDiscoverableAndInvokedViaCoreServiceLoaderOnModulePath() {
        var ebook = new Ebook(EbookFormat.PDF, Path.of("book.pdf"),
                List.of(new Chapter("JPMS", "<p>Modularidade forte</p>")));

        String output = captureStdout(() -> Plugins.loadFromClasspath().generated(ebook));

        assertTrue(output.contains("MODULARIDADE: 1"));
        assertTrue(output.contains("FORTE: 1"));
    }

    private String captureStdout(Runnable action) {
        PrintStream originalOut = System.out;
        var buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            action.run();
        } finally {
            System.setOut(originalOut);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
