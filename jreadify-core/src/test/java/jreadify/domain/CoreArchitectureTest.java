package jreadify.domain;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CoreArchitectureTest {

    private static JavaClasses coreClasses;

    @BeforeAll
    static void importCoreClasses() {
        coreClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPath(Paths.get("target/classes"));
        assertFalse(coreClasses.isEmpty(), "Classes de produção do jreadify-core devem ser carregadas");
    }

    @Test
    void domainShouldOnlyDependOnDomainAndJavaStandardLibrary() {
        classes()
                .that().resideInAPackage("jreadify.domain..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage("jreadify.domain..", "java..")
                .allowEmptyShould(false)
                .check(coreClasses);

        noClasses()
                .that().resideInAPackage("jreadify.domain..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "jreadify.application..",
                        "jreadify.plugin..",
                        "jreadify.md..",
                        "org.springframework..",
                        "jakarta..",
                        "com.itextpdf..",
                        "nl.siegmann..",
                        "org.commonmark..",
                        "org.jsoup.."
                )
                .allowEmptyShould(false)
                .check(coreClasses);
    }

    @Test
    void applicationShouldOnlyDependOnDomainPluginPortsAndJavaStandardLibrary() {
        classes()
                .that().resideInAPackage("jreadify.application..")
                .should().onlyDependOnClassesThat()
                .resideInAnyPackage(
                        "jreadify.application..",
                        "jreadify.domain..",
                        "jreadify.plugin..",
                        "java.."
                )
                .allowEmptyShould(false)
                .check(coreClasses);
    }

    @Test
    void corePackagesShouldBeFreeOfCycles() {
        slices()
                .matching("jreadify.(*)..")
                .should().beFreeOfCycles()
                .allowEmptyShould(false)
                .check(coreClasses);
    }
}
