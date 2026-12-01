package jreadify.web.controller;

import jakarta.validation.Valid;
import jreadify.web.dto.BookDetailResponse;
import jreadify.web.dto.BookSummaryResponse;
import jreadify.web.dto.CreateBookRequest;
import jreadify.web.dto.GeneratedEbook;
import jreadify.web.service.BookService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookSummaryResponse> listBooks() {
        return bookService.listBooks();
    }

    @GetMapping("/{id}")
    public BookDetailResponse getBook(@PathVariable Long id) {
        return bookService.getBook(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookDetailResponse createBook(@Valid @RequestBody CreateBookRequest request) {
        return bookService.createBook(request);
    }

    @GetMapping("/{id}/ebooks")
    public ResponseEntity<Resource> downloadEbookByQuery(
            @PathVariable Long id,
            @RequestParam(defaultValue = "PDF") String format) {
        return buildDownloadResponse(bookService.generateEbook(id, format));
    }

    @GetMapping("/{id}/ebooks/{format}")
    public ResponseEntity<Resource> downloadEbookByPath(
            @PathVariable Long id,
            @PathVariable String format) {
        return buildDownloadResponse(bookService.generateEbook(id, format));
    }

    private ResponseEntity<Resource> buildDownloadResponse(GeneratedEbook ebook) {
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(ebook.filename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(ebook.contentType()))
                .contentLength(ebook.content().length)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new ByteArrayResource(ebook.content()));
    }
}
