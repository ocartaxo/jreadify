package jreadify.web.service;

import jreadify.application.MarkdownRepository;
import jreadify.web.domain.BookChapterEntity;
import jreadify.web.domain.BookEntity;
import jreadify.web.exception.BookNotFoundException;
import jreadify.web.repository.BookRepository;

import java.util.List;
import java.util.Objects;

public class DatabaseMarkdownRepository implements MarkdownRepository {

    private final BookRepository bookRepository;
    private final Long bookId;

    public DatabaseMarkdownRepository(BookRepository bookRepository, Long bookId) {
        this.bookRepository = Objects.requireNonNull(bookRepository);
        this.bookId = Objects.requireNonNull(bookId);
    }

    @Override
    public List<String> getMarkdownContents() {
        BookEntity book = bookRepository.findWithChaptersById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
        return book.getChapters().stream()
                .map(BookChapterEntity::getMarkdownContent)
                .toList();
    }
}
