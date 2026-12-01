package jreadify.epub;

import jreadify.application.EbookAssembler;
import jreadify.domain.Chapter;
import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.epub.EpubWriter;
import nl.siegmann.epublib.service.MediatypeService;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class EPUBAssembler implements EbookAssembler {

    @Override
    public void assemble(Ebook ebook) {
        var epub = new Book();
        Path outputFileDir = ebook.outputFileDir();

        for (Chapter chapter : ebook.chapters()) {
            String html = chapter.getHtmlContent();
            String chapterTitle = chapter.getTitle();

            epub.addSection(chapterTitle,
                    new Resource(html.getBytes(StandardCharsets.UTF_8), MediatypeService.XHTML));
        }

        var epubWriter = new EpubWriter();
        try (var outputStream = Files.newOutputStream(outputFileDir)) {
            epubWriter.write(epub, outputStream);
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao criar arquivo EPUB: " + outputFileDir.toAbsolutePath(), ex);
        }
    }

    @Override
    public boolean accept(EbookFormat format) {
        return EbookFormat.EPUB.equals(format);
    }
}
