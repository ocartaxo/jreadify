package jreadify.plugin;

import jreadify.domain.EbookFormat;

import java.nio.file.Path;
import java.util.List;

public interface ReadOnlyEbook {

    EbookFormat format();

    Path outputFileDir();

    List<? extends ReadOnlyChapter> chapters();
}
