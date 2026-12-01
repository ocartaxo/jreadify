package jreadify.cli;

import jreadify.domain.EbookFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OptionsReaderCLITest {

    @Test
    void shouldUseDefaultsWhenNoArgumentsProvided() {
        var reader = new OptionsReaderCLI(new String[0]);

        assertEquals(EbookFormat.PDF, reader.getFormat());
        assertEquals(Paths.get(""), reader.getMdFilesDir());
        assertEquals(Paths.get("book.pdf"), reader.getOutputFilesDir());
        assertFalse(reader.isVerboseMode());
    }

    @Test
    void shouldParseCustomOptionsAndCleanExistingOutputDirectory(@TempDir Path tempDir) throws IOException {
        Path mdDir = Files.createDirectory(tempDir.resolve("mds"));
        Path existingOutputDir = Files.createDirectory(tempDir.resolve("html-out"));
        Files.writeString(existingOutputDir.resolve("stale.html"), "old");

        var reader = new OptionsReaderCLI(new String[]{
                "-d", mdDir.toString(),
                "-f", "html",
                "-o", existingOutputDir.toString(),
                "-v"
        });

        assertEquals(EbookFormat.HTML, reader.getFormat());
        assertEquals(mdDir, reader.getMdFilesDir());
        assertEquals(existingOutputDir, reader.getOutputFilesDir());
        assertTrue(reader.isVerboseMode());
        assertFalse(Files.exists(existingOutputDir));
    }

    @Test
    void shouldFailWhenDirectoryDoesNotExist(@TempDir Path tempDir) {
        Path nonExistent = tempDir.resolve("inexistente");

        assertThrows(IllegalArgumentException.class, () ->
                new OptionsReaderCLI(new String[]{"-d", nonExistent.toString()}));
    }

    @Test
    void shouldFailWhenFormatIsInvalid() {
        assertThrows(IllegalArgumentException.class, () ->
                new OptionsReaderCLI(new String[]{"-f", "mobi"}));
    }

    @Test
    void shouldDetectVerboseFlagBeforeFullParse() {
        String[] invalidWithVerbose = {"--unknown-flag", "-v"};
        assertTrue(OptionsReaderCLI.hasVerboseFlag(invalidWithVerbose));
        assertThrows(IllegalArgumentException.class, () -> new OptionsReaderCLI(invalidWithVerbose));
    }
}
