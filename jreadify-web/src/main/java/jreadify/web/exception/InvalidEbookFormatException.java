package jreadify.web.exception;

public class InvalidEbookFormatException extends RuntimeException {

    public InvalidEbookFormatException(String format) {
        super("Formato de e-book inválido: " + format + ". Formatos suportados: PDF, EPUB, HTML.");
    }
}
