package jreadify.epub;

import jreadify.application.EbookAssembler;
import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EPUBAssemblerTest {

    @Test
    void shouldGenerateValidEpubAndBeDiscoverableViaServiceLoader(@TempDir Path tempDir) throws IOException {
        EPUBAssembler assembler = new EPUBAssembler();
        assertTrue(assembler.accept(EbookFormat.EPUB));
        assertFalse(assembler.accept(EbookFormat.PDF));

        Path epubFile = tempDir.resolve("livro.epub");
        Ebook ebook = new Ebook(EbookFormat.EPUB, epubFile, List.of(
                new Chapter("Introdução", "<h1>Introdução</h1><p>Texto UTF-8</p>")
        ));

        assembler.assemble(ebook);

        byte[] bytes = Files.readAllBytes(epubFile);
        assertTrue(bytes.length > 100);
        assertEquals('P', (char) bytes[0]);
        assertEquals('K', (char) bytes[1]);
        assertTrue(EbookAssembler.loadFromClasspath().stream().anyMatch(EPUBAssembler.class::isInstance));
    }
}
