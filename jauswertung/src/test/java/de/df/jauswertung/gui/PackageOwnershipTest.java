package de.df.jauswertung.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Every package of the main sources belongs to exactly one module, so that a package says where its classes live and
 * no main class reaches package-private members across modules.
 */
class PackageOwnershipTest {

    private static final Path MODULES = Path.of("..");

    @Test
    void jedesPaketGehoertGenauEinemModul() throws IOException {
        Map<String, Set<String>> modulesByPackage = new TreeMap<>();
        try (Stream<Path> modules = Files.list(MODULES)) {
            for (Path module : modules.toList()) {
                Path sources = module.resolve("src/main/java");
                if (Files.isDirectory(sources)) {
                    collectPackages(module.getFileName().toString(), sources, modulesByPackage);
                }
            }
        }

        assertTrue(modulesByPackage.containsKey("de.df.jauswertung.daten"),
                "no module sources found below " + MODULES.toAbsolutePath());

        List<String> shared = modulesByPackage.entrySet().stream().filter(e -> e.getValue().size() > 1)
                .map(e -> e.getKey() + " " + e.getValue()).toList();
        assertEquals(List.of(), shared);
    }

    private static void collectPackages(String module, Path sources, Map<String, Set<String>> modulesByPackage)
            throws IOException {
        try (Stream<Path> files = Files.walk(sources)) {
            files.filter(f -> f.getFileName().toString().endsWith(".java")).map(f -> sources.relativize(f.getParent()))
                    .map(p -> p.toString().replace(p.getFileSystem().getSeparator(), ".")).distinct()
                    .forEach(p -> modulesByPackage.computeIfAbsent(p, _ -> new TreeSet<>()).add(module));
        }
    }
}
