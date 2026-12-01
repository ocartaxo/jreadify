package jreadify.web;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.junit.jupiter.api.Assertions.assertFalse;

class HexagonalArchitectureTest {

    private static JavaClasses allProjectClasses;

    @BeforeAll
    static void importAllModules() {
        var importer = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS);

        List<Path> moduleClassDirs = new ArrayList<>();
        for (String moduleDir : List.of(
                "../jreadify-core/target/classes",
                "../jreadify-pdf/target/classes",
                "../jreadify-epub/target/classes",
                "../jreadify-html/target/classes",
                "../jreadify-cli/target/classes",
                "target/classes"
        )) {
            Path path = Paths.get(moduleDir);
            if (Files.isDirectory(path)) {
                moduleClassDirs.add(path);
            }
        }

        allProjectClasses = moduleClassDirs.isEmpty()
                ? importer.importPackages("jreadify")
                : importer.importPaths(moduleClassDirs);

        assertFalse(allProjectClasses.isEmpty(), "Classes de produção do projeto devem ser importadas");
    }

    @Test
    void domainMustNotDependOnFrameworksPluginsOrApplication() {
        classes()
                .that().resideInAPackage("jreadify.domain..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("jreadify.domain..", "java..")
                .allowEmptyShould(false)
                .check(allProjectClasses);
    }

    @Test
    void applicationMustNotDependOnConcreteAdaptersOrExternalFrameworks() {
        noClasses()
                .that().resideInAPackage("jreadify.application..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "jreadify.pdf..",
                        "jreadify.epub..",
                        "jreadify.html..",
                        "jreadify.md..",
                        "jreadify.cli..",
                        "jreadify.web..",
                        "org.springframework..",
                        "jakarta..",
                        "com.itextpdf..",
                        "nl.siegmann..",
                        "org.commonmark..",
                        "org.jsoup.."
                )
                .allowEmptyShould(false)
                .check(allProjectClasses);
    }

    @Test
    void secondaryFormatAdaptersMustBeIsolatedFromDrivingAdaptersAndSpring() {
        noClasses()
                .that().resideInAnyPackage("jreadify.pdf..", "jreadify.epub..", "jreadify.html..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("jreadify.cli..", "jreadify.web..", "org.springframework..")
                .allowEmptyShould(false)
                .check(allProjectClasses);
    }

    @Test
    void webControllersMustNotBypassServiceLayerOrExposeJpaEntities() {
        noClasses()
                .that().resideInAPackage("jreadify.web.controller..")
                .should().dependOnClassesThat()
                .resideInAnyPackage("jreadify.web.repository..", "jreadify.web.domain..")
                .allowEmptyShould(false)
                .check(allProjectClasses);
    }

    @Test
    void allJReadifySlicesMustBeFreeOfCycles() {
        slices()
                .matching("jreadify.(*)..")
                .should().beFreeOfCycles()
                .allowEmptyShould(false)
                .check(allProjectClasses);
    }
}
