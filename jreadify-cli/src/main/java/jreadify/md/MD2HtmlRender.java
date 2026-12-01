package jreadify.md;

import jreadify.domain.Chapter;
import jreadify.domain.builder.ChapterBuilder;
import jreadify.plugin.Plugins;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.stream.Stream;

@Component
public class MD2HtmlRender {

    private final Plugins plugins;

    public MD2HtmlRender(Plugins plugins) {
        this.plugins = plugins;
    }

    public List<Chapter> render(Path mdFilesDir) {
        return getMDFiles(mdFilesDir).stream()
                .map(this::renderChapter)
                .toList();
    }

    private Chapter renderChapter(Path mdFile) {
        var chapterBuilder = new ChapterBuilder();
        Node document = parseMarkdown(mdFile, chapterBuilder);
        String rawHtml = renderToHtml(document);
        String styledHtml = plugins.rendered(rawHtml);
        return chapterBuilder.withHtmlContent(styledHtml).build();
    }

    private Node parseMarkdown(Path mdFile, ChapterBuilder chapterBuilder) {
        Parser parser = Parser.builder().build();
        try (var reader = Files.newBufferedReader(mdFile, StandardCharsets.UTF_8)) {
            Node document = parser.parseReader(reader);
            document.accept(new TitleExtractor(chapterBuilder));
            return document;
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao fazer parse do arquivo " + mdFile, ex);
        }
    }

    private String renderToHtml(Node document) {
        return HtmlRenderer.builder().build().render(document);
    }

    private List<Path> getMDFiles(Path mdFilesDir) {
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:*.md");
        try (Stream<Path> mdFiles = Files.list(mdFilesDir)) {
            return mdFiles
                    .filter(Files::isRegularFile)
                    .filter(path -> matcher.matches(path.getFileName()))
                    .sorted()
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Erro tentando encontrar arquivos .md em " + mdFilesDir.toAbsolutePath(), ex);
        }
    }
}
