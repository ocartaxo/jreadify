package jreadify.application;

import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;
import jreadify.plugin.Plugins;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JReadifyTest {

    @Mock
    private MarkdownRenderer markdownRenderer;

    @Mock
    private EbookAssembler pdfAssembler;

    @Mock
    private Plugins plugins;

    @Test
    void shouldSelectMatchingAssemblerAndTriggerAfterGenerateHook() {
        List<String> mds = List.of("# Cap 1");
        Path outFile = Path.of("book.pdf");
        Chapter ch = new Chapter("Cap 1", "<h1>Cap 1</h1>");

        when(markdownRenderer.render(eq(mds), any())).thenReturn(List.of(ch));
        when(pdfAssembler.accept(EbookFormat.PDF)).thenReturn(true);

        JReadify jReadify = new JReadify(markdownRenderer, List.of(pdfAssembler), plugins);
        jReadify.execute(stubParams(EbookFormat.PDF, () -> mds, outFile));

        ArgumentCaptor<Ebook> ebookCaptor = ArgumentCaptor.forClass(Ebook.class);
        verify(pdfAssembler).assemble(ebookCaptor.capture());
        verify(plugins).generated(ebookCaptor.getValue());

        assertEquals(EbookFormat.PDF, ebookCaptor.getValue().format());
        assertEquals(List.of(ch), ebookCaptor.getValue().chapters());
    }

    @Test
    void shouldFailWhenNoAssemblerAcceptsFormat() {
        List<String> mds = List.of();
        when(markdownRenderer.render(eq(mds), any())).thenReturn(List.of());
        when(pdfAssembler.accept(EbookFormat.EPUB)).thenReturn(false);

        JReadify jReadify = new JReadify(markdownRenderer, List.of(pdfAssembler), plugins);

        assertThrows(IllegalArgumentException.class, () ->
                jReadify.execute(stubParams(EbookFormat.EPUB, () -> mds, Path.of("book.epub"))));
    }

    private JReadifyParams stubParams(EbookFormat format, MarkdownRepository repository, Path outFile) {
        return new JReadifyParams() {
            @Override
            public MarkdownRepository getMarkdownRepository() {
                return repository;
            }

            @Override
            public EbookFormat getFormat() {
                return format;
            }

            @Override
            public Path getOutputFilesDir() {
                return outFile;
            }
        };
    }
}
