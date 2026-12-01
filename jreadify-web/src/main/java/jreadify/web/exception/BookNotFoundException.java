package jreadify.web.exception;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long bookId) {
        super("Livro não encontrado com id: " + bookId);
    }
}
