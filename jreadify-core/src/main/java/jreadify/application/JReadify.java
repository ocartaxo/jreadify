package jreadify.application;

import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;
import jreadify.plugin.Plugins;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class JReadify {

    private final MarkdownRenderer markdownRenderer;
    private final List<EbookAssembler> ebookAssemblers;
    private final Plugins plugins;

    public JReadify(MarkdownRenderer markdownRenderer, List<EbookAssembler> ebookAssemblers, Plugins plugins) {
        this.markdownRenderer = Objects.requireNonNull(markdownRenderer);
        this.ebookAssemblers = List.copyOf(ebookAssemblers);
        this.plugins = Objects.requireNonNull(plugins);
    }

    public void execute(JReadifyParams params) {
        EbookFormat format = params.getFormat();
        MarkdownRepository markdownRepository = params.getMarkdownRepository();
        Path outputFilesDir = params.getOutputFilesDir();

        List<String> markdownContents = markdownRepository.getMarkdownContents();
        List<Chapter> chapters = markdownRenderer.render(markdownContents, plugins::rendered);
        Ebook ebook = new Ebook(format, outputFilesDir, chapters);

        var ebookAssembler = ebookAssemblers.stream()
                .filter(assembler -> assembler.accept(format))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Formato de ebook inválido: " + format));

        ebookAssembler.assemble(ebook);

        plugins.generated(ebook);
    }
}
