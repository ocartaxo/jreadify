package jreadify.md;

import jreadify.domain.Chapter;
import jreadify.plugin.Plugins;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MD2HtmlRenderTest {

    @Test
    void shouldRenderMarkdownFilesInSortedOrderAndExtractFormattedHeadings(@TempDir Path tempDir) throws IOException {
        Files.writeString(tempDir.resolve("02-segundo.md"), "# *SOLID* com `Java`\n\nTexto 2.");
        Files.writeString(tempDir.resolve("01-primeiro.md"), "# Introdução\n\nTexto 1.");
        Files.writeString(tempDir.resolve("ignorar.txt"), "Não é markdown");

        Plugins plugins = new Plugins(
                List.of(html -> html + "<!--styled-->"),
                List.of()
        );
        MD2HtmlRender renderer = new MD2HtmlRender(plugins);

        List<Chapter> chapters = renderer.render(tempDir);

        assertEquals(2, chapters.size());
        assertEquals("Introdução", chapters.get(0).getTitle());
        assertTrue(chapters.get(0).getHtmlContent().contains("<h1>Introdução</h1>"));
        assertTrue(chapters.get(0).getHtmlContent().endsWith("<!--styled-->"));

        assertEquals("SOLID com Java", chapters.get(1).getTitle());
        assertTrue(chapters.get(1).getHtmlContent().contains("<em>SOLID</em>"));
    }
}
