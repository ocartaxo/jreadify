package jreadify.html;

import jreadify.application.EbookAssembler;
import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HTMLAssemblerTest {

    @Test
    void shouldGenerateSanitizedHtmlFilesAndBeDiscoverableViaServiceLoader(@TempDir Path tempDir) throws IOException {
        HTMLAssembler assembler = new HTMLAssembler();
        assertTrue(assembler.accept(EbookFormat.HTML));
        assertFalse(assembler.accept(EbookFormat.PDF));

        Path htmlDir = tempDir.resolve("ebook-html");
        Ebook ebook = new Ebook(EbookFormat.HTML, htmlDir, List.of(
                new Chapter("Coesão & Acoplamento!", "<h1>Coesão</h1><p>Módulos limpos.</p>")
        ));

        assembler.assemble(ebook);

        Path generated = htmlDir.resolve("1_coesaoacoplamento.html");
        assertTrue(Files.exists(generated));
        assertTrue(Files.readString(generated, StandardCharsets.UTF_8).contains("Módulos limpos."));
        assertTrue(EbookAssembler.loadFromClasspath().stream().anyMatch(HTMLAssembler.class::isInstance));
    }
}
