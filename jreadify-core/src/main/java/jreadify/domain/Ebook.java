package jreadify.domain;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public record Ebook(
        EbookFormat format,
        Path outputFileDir,
        List<Chapter> chapters
) {

    public Ebook {
        Objects.requireNonNull(format, "Formato do ebook não pode ser nulo");
        Objects.requireNonNull(outputFileDir, "Caminho de saída do ebook não pode ser nulo");
        chapters = chapters == null ? List.of() : List.copyOf(chapters);
    }

    public boolean isLastChapter(Chapter chapter) {
        if (this.chapters.isEmpty() || chapter == null) {
            return false;
        }
        return this.chapters.get(this.chapters.size() - 1).equals(chapter);
    }
}
