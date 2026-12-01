package jreadify.plugin;

import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PluginsTest {

    @Test
    void shouldChainAfterRenderPluginsInOrder() {
        AfterRenderPlugin p1 = html -> html + "<!--p1-->";
        AfterRenderPlugin p2 = html -> html.replace("<h1>", "<h1 class=\"styled\">");
        Plugins plugins = new Plugins(List.of(p1, p2), List.of());

        Chapter chapter = new Chapter();
        chapter.setTitle("Cap 1");
        chapter.setHtmlContent("<h1>Cap 1</h1>");

        plugins.rendered(chapter);

        assertEquals("<h1 class=\"styled\">Cap 1</h1><!--p1-->", chapter.getHtmlContent());
    }

    @Test
    void shouldInvokeAllAfterGeneratePluginsWithReadOnlyEbook() {
        List<String> events = new ArrayList<>();
        AfterGeneratePlugin g1 = ebook -> events.add("g1:" + ebook.format());
        AfterGeneratePlugin g2 = ebook -> events.add("g2:" + ebook.chapters().size());
        Plugins plugins = new Plugins(List.of(), List.of(g1, g2));

        Chapter chapter = new Chapter();
        chapter.setTitle("Cap 1");
        chapter.setHtmlContent("<p>Conteúdo</p>");
        Ebook ebook = new Ebook(EbookFormat.HTML, Path.of("book.html"), List.of(chapter));

        plugins.generated(ebook);

        assertEquals(List.of("g1:HTML", "g2:1"), events);
    }
}
