package jreadify.cli;

import jreadify.application.JReadify;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication(scanBasePackages = {"jreadify"})
public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        boolean verboseMode = OptionsReaderCLI.hasVerboseFlag(args);
        try {
            var cliOptions = new OptionsReaderCLI(args);
            verboseMode = cliOptions.isVerboseMode();

            var app = new SpringApplication(Main.class);
            app.setBannerMode(Banner.Mode.OFF);
            app.setWebApplicationType(WebApplicationType.NONE);

            try (ConfigurableApplicationContext context = app.run(args)) {
                JReadify jReadify = context.getBean(JReadify.class);
                jReadify.execute(cliOptions);
            }

            log.info("Arquivo gerado com sucesso! Path: {}", cliOptions.getOutputFilesDir());
        } catch (Exception ex) {
            if (verboseMode) {
                log.error("Erro ao gerar arquivo: {}", ex.getMessage(), ex);
            } else {
                log.error("Erro ao gerar arquivo: {}", ex.getMessage());
            }
            System.exit(1);
        }
    }
}
