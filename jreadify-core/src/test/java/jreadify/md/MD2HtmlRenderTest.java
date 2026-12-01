package jreadify.md;

import jreadify.domain.Chapter;
import jreadify.plugin.Plugins;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MD2HtmlRenderTest {

    @Test
    void shouldRenderMarkdownStringsAndExtractFormattedHeadings() {
        List<String> markdowns = List.of(
                "# Introdução\n\nTexto 1.",
                "# *SOLID* com `Java`\n\nTexto 2."
        );

        Plugins plugins = new Plugins(
                List.of(html -> html + "<!--styled-->"),
                List.of()
        );
        MD2HtmlRender renderer = new MD2HtmlRender(plugins);

        List<Chapter> chapters = renderer.render(markdowns);

        assertEquals(2, chapters.size());
        assertEquals("Introdução", chapters.get(0).title());
        assertTrue(chapters.get(0).htmlContent().contains("<h1>Introdução</h1>"));
        assertTrue(chapters.get(0).htmlContent().endsWith("<!--styled-->"));

        assertEquals("SOLID com Java", chapters.get(1).title());
        assertTrue(chapters.get(1).htmlContent().contains("<em>SOLID</em>"));
    }
}
