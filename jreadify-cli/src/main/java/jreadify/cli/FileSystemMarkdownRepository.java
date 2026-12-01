package jreadify.cli;

import jreadify.application.MarkdownRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class FileSystemMarkdownRepository implements MarkdownRepository {

    private final Path mdFilesDir;

    public FileSystemMarkdownRepository(Path mdFilesDir) {
        this.mdFilesDir = Objects.requireNonNull(mdFilesDir, "Diretório de arquivos Markdown não pode ser nulo");
    }

    public Path getMdFilesDir() {
        return mdFilesDir;
    }

    @Override
    public List<String> getMarkdownContents() {
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:*.md");
        try (Stream<Path> mdFiles = Files.list(mdFilesDir)) {
            return mdFiles
                    .filter(Files::isRegularFile)
                    .filter(path -> matcher.matches(path.getFileName()))
                    .sorted()
                    .map(this::readMarkdownFile)
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Erro tentando encontrar arquivos .md em " + mdFilesDir.toAbsolutePath(), ex);
        }
    }

    private String readMarkdownFile(Path mdFile) {
        try {
            return Files.readString(mdFile, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao ler arquivo Markdown: " + mdFile.toAbsolutePath(), ex);
        }
    }
}
