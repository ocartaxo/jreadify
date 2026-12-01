package jreadify.pdf;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PDFAssemblerTest {

    @Test
    void shouldGenerateValidPdfAndBeDiscoverableViaServiceLoader(@TempDir Path tempDir) throws IOException {
        PDFAssembler assembler = new PDFAssembler();
        assertTrue(assembler.accept(EbookFormat.PDF));
        assertFalse(assembler.accept(EbookFormat.EPUB));

        Path pdfFile = tempDir.resolve("livro.pdf");
        Ebook ebook = new Ebook(EbookFormat.PDF, pdfFile, List.of(
                new Chapter("Cap 1", "<h1>Cap 1</h1><p>Conteúdo 1</p>"),
                new Chapter("Cap 2", "<h1>Cap 2</h1><p>Conteúdo 2</p>")
        ));

        assembler.assemble(ebook);

        byte[] bytes = Files.readAllBytes(pdfFile);
        assertTrue(bytes.length > 100);
        assertEquals("%PDF-", new String(bytes, 0, 5, StandardCharsets.US_ASCII));
        assertTrue(EbookAssembler.loadFromClasspath().stream().anyMatch(PDFAssembler.class::isInstance));
    }
}
