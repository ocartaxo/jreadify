package jreadify.cli;

import jreadify.application.JReadify;
import jreadify.application.JReadifyParams;
import jreadify.application.MarkdownRepository;
import jreadify.domain.EbookFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = Main.class)
class JReadifyIntegrationTest {

    @Autowired
    private JReadify jReadify;

    @Test
    void shouldGeneratePdfEpubAndHtmlEndToEnd(@TempDir Path tempDir) throws IOException {
        Path mdDir = Files.createDirectory(tempDir.resolve("livro"));
        Files.writeString(mdDir.resolve("02-solid.md"),
                "# Princípios S.O.L.I.D.\n\nCódigo limpo e extensível.", StandardCharsets.UTF_8);
        Files.writeString(mdDir.resolve("01-orientacao-objetos.md"),
                "# Para que serve OO?\n\nOrientação a Objetos em ação.", StandardCharsets.UTF_8);
        Files.writeString(mdDir.resolve("ignorar.txt"), "Ignorado", StandardCharsets.UTF_8);

        // 1. PDF
        Path pdfOut = tempDir.resolve("saida.pdf");
        jReadify.execute(params(EbookFormat.PDF, mdDir, pdfOut));
        assertTrue(Files.exists(pdfOut));
        byte[] pdfBytes = Files.readAllBytes(pdfOut);
        assertTrue(pdfBytes.length > 100);
        assertEquals("%PDF-", new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII));

        // 2. EPUB
        Path epubOut = tempDir.resolve("saida.epub");
        jReadify.execute(params(EbookFormat.EPUB, mdDir, epubOut));
        assertTrue(Files.exists(epubOut));
        byte[] epubBytes = Files.readAllBytes(epubOut);
        assertTrue(epubBytes.length > 100);
        assertEquals('P', (char) epubBytes[0]);
        assertEquals('K', (char) epubBytes[1]);

        // 3. HTML
        Path htmlOut = tempDir.resolve("saida-html");
        jReadify.execute(params(EbookFormat.HTML, mdDir, htmlOut));
        Path ch1 = htmlOut.resolve("1_paraqueserveoo.html");
        Path ch2 = htmlOut.resolve("2_principiossolid.html");
        assertTrue(Files.exists(ch1));
        assertTrue(Files.exists(ch2));
        assertTrue(Files.readString(ch1, StandardCharsets.UTF_8).contains("Orientação a Objetos em ação."));
    }

    private JReadifyParams params(EbookFormat format, Path mdDir, Path out) {
        return new JReadifyParams() {
            @Override
            public MarkdownRepository getMarkdownRepository() {
                return new FileSystemMarkdownRepository(mdDir);
            }

            @Override
            public EbookFormat getFormat() {
                return format;
            }

            @Override
            public Path getOutputFilesDir() {
                return out;
            }
        };
    }
}
