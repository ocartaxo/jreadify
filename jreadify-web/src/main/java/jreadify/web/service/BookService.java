package jreadify.web.service;

import jreadify.application.JReadify;
import jreadify.application.JReadifyParams;
import jreadify.application.MarkdownRepository;
import jreadify.domain.EbookFormat;
import jreadify.web.domain.BookEntity;
import jreadify.web.dto.BookDetailResponse;
import jreadify.web.dto.BookSummaryResponse;
import jreadify.web.dto.ChapterResponse;
import jreadify.web.dto.CreateBookRequest;
import jreadify.web.dto.CreateChapterRequest;
import jreadify.web.dto.GeneratedEbook;
import jreadify.web.exception.BookNotFoundException;
import jreadify.web.exception.InvalidEbookFormatException;
import jreadify.web.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final JReadify jReadify;

    public BookService(BookRepository bookRepository, JReadify jReadify) {
        this.bookRepository = bookRepository;
        this.jReadify = jReadify;
    }

    @Transactional(readOnly = true)
    public List<BookSummaryResponse> listBooks() {
        return bookRepository.findAll().stream()
                .map(book -> new BookSummaryResponse(book.getId(), book.getTitle()))
                .toList();
    }

    @Transactional(readOnly = true)
    public BookDetailResponse getBook(Long id) {
        BookEntity book = bookRepository.findWithChaptersById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return toDetailResponse(book);
    }

    @Transactional
    public BookDetailResponse createBook(CreateBookRequest request) {
        BookEntity book = new BookEntity(request.title());
        request.chapters().stream()
                .sorted(Comparator.comparingInt(CreateChapterRequest::chapterOrder))
                .forEach(ch -> book.addChapter(ch.chapterOrder(), ch.title(), ch.markdownContent()));

        BookEntity saved = bookRepository.save(book);
        return toDetailResponse(saved);
    }

    @Transactional(readOnly = true)
    public GeneratedEbook generateEbook(Long bookId, String rawFormat) {
        EbookFormat format = parseFormat(rawFormat);
        BookEntity book = bookRepository.findWithChaptersById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        String slug = slugify(book.getTitle());
        MarkdownRepository markdownRepository = new DatabaseMarkdownRepository(bookRepository, bookId);

        Path tempDir = createIsolatedTempDir();
        try {
            Path outputTarget = format == EbookFormat.HTML
                    ? tempDir.resolve("ebook-html")
                    : tempDir.resolve(slug + "." + format.name().toLowerCase(Locale.ROOT));

            jReadify.execute(webParams(markdownRepository, format, outputTarget));

            return switch (format) {
                case PDF -> new GeneratedEbook(
                        slug + ".pdf",
                        "application/pdf",
                        Files.readAllBytes(outputTarget)
                );
                case EPUB -> new GeneratedEbook(
                        slug + ".epub",
                        "application/epub+zip",
                        Files.readAllBytes(outputTarget)
                );
                case HTML -> new GeneratedEbook(
                        slug + "-html.zip",
                        "application/zip",
                        zipDirectory(outputTarget)
                );
            };
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao empacotar e-book gerado para o livro " + bookId, ex);
        } finally {
            deleteRecursivelyQuietly(tempDir);
        }
    }

    private EbookFormat parseFormat(String rawFormat) {
        if (rawFormat == null || rawFormat.isBlank()) {
            throw new InvalidEbookFormatException(String.valueOf(rawFormat));
        }
        try {
            return EbookFormat.valueOf(rawFormat.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvalidEbookFormatException(rawFormat);
        }
    }

    private JReadifyParams webParams(MarkdownRepository repository, EbookFormat format, Path outputTarget) {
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
                return outputTarget;
            }
        };
    }

    private Path createIsolatedTempDir() {
        try {
            return Files.createTempDirectory("jreadify-web-");
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível criar diretório temporário isolado", ex);
        }
    }

    private byte[] zipDirectory(Path sourceDir) throws IOException {
        var byteStream = new ByteArrayOutputStream();
        try (var zipOut = new ZipOutputStream(byteStream);
             Stream<Path> files = Files.list(sourceDir)) {
            List<Path> sortedFiles = files.filter(Files::isRegularFile).sorted().toList();
            for (Path file : sortedFiles) {
                zipOut.putNextEntry(new ZipEntry(file.getFileName().toString()));
                Files.copy(file, zipOut);
                zipOut.closeEntry();
            }
        }
        return byteStream.toByteArray();
    }

    private void deleteRecursivelyQuietly(Path dir) {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ex) {
                            log.warn("Falha ao remover arquivo temporário {}: {}", path, ex.getMessage());
                        }
                    });
        } catch (IOException ex) {
            log.warn("Falha ao limpar diretório temporário {}: {}", dir, ex.getMessage());
        }
    }

    private String slugify(String title) {
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return normalized.isBlank() ? "ebook" : normalized;
    }

    private BookDetailResponse toDetailResponse(BookEntity book) {
        List<ChapterResponse> chapters = book.getChapters().stream()
                .map(c -> new ChapterResponse(
                        c.getId(),
                        c.getChapterOrder(),
                        c.getTitle(),
                        c.getMarkdownContent()))
                .toList();
        return new BookDetailResponse(book.getId(), book.getTitle(), chapters);
    }
}
