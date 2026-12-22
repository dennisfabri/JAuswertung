package de.df.jauswertung.core;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;

import de.df.jauswertung.util.BetaFeature;
import de.df.jauswertung.util.Utils;

/**
 * The application layer stays free of UI, printing and plugins, so its use cases run and are tested without a GUI. Its
 * dependencies bring Swing onto the class path, so only this rule keeps it out. Process-wide state (preferences,
 * system properties such as {@code user.dir}, environment variables, beta flags) is passed in by the plugin layer, not
 * read here.
 */
class ModuleRulesTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter().importPath(Path.of("target", "classes"));
    }

    @Test
    void keineKlasseHaengtVonOberflaecheDruckOderPluginsAb() {
        noClasses().should().dependOnClassesThat().resideInAnyPackage("javax.swing..", "java.awt..", "javax.print..",
                "de.df.jutils.gui..", "de.df.jutils.print..", "de.df.jutils.plugin..", "de.df.jauswertung.gui..",
                "de.df.jauswertung.print..")
                .check(classes);
    }

    @Test
    void keineKlasseLiestProzessweitenZustand() {
        noClasses().should().dependOnClassesThat().resideInAPackage("java.util.prefs..")
                .orShould().callMethod(Utils.class, "getPreferences")
                .orShould().dependOnClassesThat().belongToAnyOf(BetaFeature.class)
                .orShould().callMethod(System.class, "getProperty", String.class)
                .orShould().callMethod(System.class, "getProperty", String.class, String.class)
                .orShould().callMethod(System.class, "getProperties")
                .orShould().callMethod(System.class, "getenv")
                .orShould().callMethod(System.class, "getenv", String.class)
                .orShould().callMethod(Boolean.class, "getBoolean", String.class)
                .orShould().callMethod(Integer.class, "getInteger", String.class)
                .orShould().callMethod(Long.class, "getLong", String.class)
                .check(classes);
    }
}
