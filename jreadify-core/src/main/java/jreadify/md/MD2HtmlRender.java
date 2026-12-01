package jreadify.md;

import jreadify.application.MarkdownRenderer;
import jreadify.domain.Chapter;
import jreadify.domain.builder.ChapterBuilder;
import jreadify.plugin.Plugins;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.List;
import java.util.Objects;

public class MD2HtmlRender implements MarkdownRenderer {

    private final Plugins plugins;

    public MD2HtmlRender(Plugins plugins) {
        this.plugins = Objects.requireNonNull(plugins);
    }

    @Override
    public List<Chapter> render(List<String> markdownContents) {
        Objects.requireNonNull(markdownContents, "Conteúdos Markdown não podem ser nulos");
        return markdownContents.stream()
                .map(this::renderChapter)
                .toList();
    }

    private Chapter renderChapter(String markdownContent) {
        var chapterBuilder = new ChapterBuilder();
        Node document = parseMarkdown(markdownContent != null ? markdownContent : "", chapterBuilder);
        String rawHtml = renderToHtml(document);
        String styledHtml = plugins.rendered(rawHtml);
        return chapterBuilder.withHtmlContent(styledHtml).build();
    }

    private Node parseMarkdown(String markdownContent, ChapterBuilder chapterBuilder) {
        Parser parser = Parser.builder().build();
        Node document = parser.parse(markdownContent);
        document.accept(new TitleExtractor(chapterBuilder));
        return document;
    }

    private String renderToHtml(Node document) {
        return HtmlRenderer.builder().build().render(document);
    }
}
