package de.df.jauswertung;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.equivalentTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import javax.swing.KeyStroke;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import de.df.jauswertung.gui.util.I18n;

/**
 * The model module stays free of UI and printing. Its only exception is {@link I18n#getKeyStroke}, see
 * <i>Dependency Rules</i> in {@code AGENTS.md}.
 */
class ModuleRulesTest {

    private static final String[] OBERFLAECHE = { "javax.swing..", "java.awt..", "javax.print..", "de.df.jutils.gui..",
            "de.df.jutils.print..", "de.df.jutils.plugin.." };

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_JARS).importPackages("de.df.jauswertung");
    }

    @Test
    void keineKlasseHaengtVonOberflaecheOderDruckAb() {
        noClasses().that().doNotBelongToAnyOf(I18n.class).should().dependOnClassesThat()
                .resideInAnyPackage(OBERFLAECHE).check(classes);
    }

    @Test
    void i18nHaengtNurVonKeyStrokeAb() {
        noClasses().that().belongToAnyOf(I18n.class).should().dependOnClassesThat(
                resideInAnyPackage(OBERFLAECHE).and(not(equivalentTo(KeyStroke.class))))
                .check(classes);
    }
}
