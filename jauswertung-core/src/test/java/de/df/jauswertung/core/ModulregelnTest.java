package de.df.jauswertung.core;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;

/**
 * The application layer stays free of UI, printing and plugins, so its use cases run and are tested without a GUI. Its
 * dependencies bring Swing onto the class path, so only this rule keeps it out.
 */
class ModulregelnTest {

    private static JavaClasses klassen;

    @BeforeAll
    static void importiere() {
        klassen = new ClassFileImporter().importPath(Path.of("target", "classes"));
    }

    @Test
    void keineKlasseHaengtVonOberflaecheDruckOderPluginsAb() {
        noClasses().should().dependOnClassesThat().resideInAnyPackage("javax.swing..", "java.awt..", "javax.print..",
                "de.df.jutils.gui..", "de.df.jutils.print..", "de.df.jutils.plugin..", "de.df.jauswertung.gui.plugins..")
                .check(klassen);
    }
}
