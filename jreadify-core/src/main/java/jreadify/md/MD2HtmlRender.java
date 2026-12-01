package jreadify.md;

import jreadify.application.MarkdownRenderer;
import jreadify.domain.Chapter;
import jreadify.domain.builder.ChapterBuilder;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

public class MD2HtmlRender implements MarkdownRenderer {

    @Override
    public List<Chapter> render(List<String> markdownContents, UnaryOperator<String> htmlTransformer) {
        Objects.requireNonNull(markdownContents, "Conteúdos Markdown não podem ser nulos");
        Objects.requireNonNull(htmlTransformer, "Transformador HTML não pode ser nulo");
        return markdownContents.stream()
                .map(md -> renderChapter(md, htmlTransformer))
                .toList();
    }

    private Chapter renderChapter(String markdownContent, UnaryOperator<String> htmlTransformer) {
        var chapterBuilder = new ChapterBuilder();
        Node document = parseMarkdown(markdownContent != null ? markdownContent : "", chapterBuilder);
        String rawHtml = renderToHtml(document);
        String transformedHtml = htmlTransformer.apply(rawHtml);
        return chapterBuilder.withHtmlContent(transformedHtml).build();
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
