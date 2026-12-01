package jreadify.domain;

import jreadify.plugin.ReadOnlyEbook;

import java.nio.file.Path;
import java.util.List;

public record Ebook(
        EbookFormat format,
        Path outputFileDir,
        List<Chapter> chapters
) implements ReadOnlyEbook {

    public boolean isLastChapter(Chapter chapter) {
        if (this.chapters == null || this.chapters.isEmpty() || chapter == null) {
            return false;
        }
        return this.chapters.get(this.chapters.size() - 1).equals(chapter);
    }
}
