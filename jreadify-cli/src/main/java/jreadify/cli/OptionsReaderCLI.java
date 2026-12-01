package jreadify.cli;

import jreadify.application.JReadifyParams;
import jreadify.application.MarkdownRepository;
import jreadify.domain.EbookFormat;
import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Stream;

class OptionsReaderCLI implements JReadifyParams {

    private EbookFormat format;
    private boolean verboseMode;
    private Path mdFilesDir;
    private Path outputFilesDir;

    OptionsReaderCLI(String[] args) {
        this.verboseMode = hasVerboseFlag(args);

        Options options = createOptions();
        CommandLine cmd = parseArguments(args, options);

        handleVerboseMode(cmd);
        handleMdFilesDir(cmd);
        handleFormat(cmd);
        handleOutputFilesDir(cmd);
    }

    static boolean hasVerboseFlag(String[] args) {
        if (args == null) {
            return false;
        }
        return Arrays.stream(args).anyMatch(arg -> "-v".equals(arg) || "--verbose".equals(arg));
    }

    private Options createOptions() {
        Options options = new Options();
        options.addOption(new Option("d", "dir", true,
                "Diretório que contém os arquivos md. Default: diretório atual."));
        options.addOption(new Option("f", "format", true,
                "Formato de saída do ebook. Pode ser: pdf, epub ou html. Default: pdf"));
        options.addOption(new Option("o", "output", true,
                "Arquivo/diretório de saída do ebook. Default: book.{formato}."));
        options.addOption(new Option("v", "verbose", false,
                "Habilita modo verboso. Default: false"));
        return options;
    }

    private CommandLine parseArguments(String[] args, Options options) {
        var cmdParser = new DefaultParser();
        try {
            String[] safeArgs = args != null ? args : new String[0];
            return cmdParser.parse(options, safeArgs);
        } catch (ParseException ex) {
            var help = new HelpFormatter();
            help.printHelp("jreadify", options);
            throw new IllegalArgumentException("Opção inválida", ex);
        }
    }

    private void handleVerboseMode(CommandLine cmd) {
        this.verboseMode = cmd.hasOption("verbose");
    }

    private void handleMdFilesDir(CommandLine cmd) {
        String mdDirName = cmd.getOptionValue("dir");
        if (mdDirName != null) {
            this.mdFilesDir = Paths.get(mdDirName);
            if (!Files.isDirectory(this.mdFilesDir)) {
                throw new IllegalArgumentException(mdDirName + " não é um diretório.");
            }
        } else {
            this.mdFilesDir = Paths.get("");
        }
    }

    private void handleFormat(CommandLine cmd) {
        String ebookFormat = cmd.getOptionValue("format");
        if (ebookFormat != null) {
            try {
                this.format = EbookFormat.valueOf(ebookFormat.toUpperCase());
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Formato de ebook inválido: " + ebookFormat, ex);
            }
        } else {
            this.format = EbookFormat.PDF;
        }
    }

    private void handleOutputFilesDir(CommandLine cmd) {
        String ebookOutputName = cmd.getOptionValue("output");
        if (ebookOutputName != null) {
            this.outputFilesDir = Paths.get(ebookOutputName);
        } else {
            this.outputFilesDir = Paths.get("book." + format.name().toLowerCase());
        }

        try {
            if (Files.exists(this.outputFilesDir)) {
                if (Files.isDirectory(this.outputFilesDir)) {
                    try (Stream<Path> walk = Files.walk(this.outputFilesDir)) {
                        walk.sorted(Comparator.reverseOrder())
                                .forEach(path -> {
                                    try {
                                        Files.delete(path);
                                    } catch (IOException ex) {
                                        throw new IllegalArgumentException(
                                                "Erro ao limpar diretório de saída: " + path, ex);
                                    }
                                });
                    }
                } else {
                    Files.deleteIfExists(this.outputFilesDir);
                }
            }

            Path parent = this.outputFilesDir.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException | SecurityException ex) {
            throw new IllegalArgumentException(
                    "Ocorreu um erro ao preparar o caminho de saída: " + this.outputFilesDir, ex);
        }
    }

    boolean isVerboseMode() {
        return verboseMode;
    }

    Path getMdFilesDir() {
        return mdFilesDir;
    }

    @Override
    public MarkdownRepository getMarkdownRepository() {
        return new FileSystemMarkdownRepository(mdFilesDir);
    }

    @Override
    public EbookFormat getFormat() {
        return format;
    }

    @Override
    public Path getOutputFilesDir() {
        return outputFilesDir;
    }
}
