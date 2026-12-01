package jreadify.application;

import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;
import jreadify.md.MD2HtmlRender;
import jreadify.plugin.Plugins;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class JReadify {

    private final MD2HtmlRender md2HtmlRender;
    private final List<EbookAssembler> ebookAssemblers;
    private final Plugins plugins;

    public JReadify(MD2HtmlRender md2HtmlRender, List<EbookAssembler> ebookAssemblers, Plugins plugins) {
        this.md2HtmlRender = Objects.requireNonNull(md2HtmlRender);
        this.ebookAssemblers = List.copyOf(ebookAssemblers);
        this.plugins = Objects.requireNonNull(plugins);
    }

    public void execute(JReadifyParams params) {
        EbookFormat format = params.getFormat();
        Path mdFilesDir = params.getMdFilesDir();
        Path outputFilesDir = params.getOutputFilesDir();

        List<Chapter> chapters = md2HtmlRender.render(mdFilesDir);
        Ebook ebook = new Ebook(format, outputFilesDir, chapters);

        var ebookAssembler = ebookAssemblers.stream()
                .filter(assembler -> assembler.accept(format))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Formato de ebook inválido: " + format));

        ebookAssembler.assemble(ebook);

        plugins.generated(ebook);
    }
}
