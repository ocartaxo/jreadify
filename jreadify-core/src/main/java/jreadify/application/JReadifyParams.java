package jreadify.application;

import jreadify.domain.EbookFormat;

import java.nio.file.Path;

public interface JReadifyParams {

    MarkdownRepository getMarkdownRepository();

    EbookFormat getFormat();

    Path getOutputFilesDir();
}
