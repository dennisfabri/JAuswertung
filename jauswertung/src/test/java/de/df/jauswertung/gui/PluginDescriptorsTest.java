package de.df.jauswertung.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import de.df.jutils.plugin.IFeature;
import de.df.jutils.plugin.data.PluginData;
import de.df.jutils.plugin.exception.FormatErrorException;
import de.df.jutils.plugin.io.Dependency;
import de.df.jutils.plugin.io.PluginXMLReader;

/**
 * The plugin descriptors of the three applications are read at runtime only; this test makes a wrong class name, a
 * missing dependency or an undeclared lookup fail the build.
 */
class PluginDescriptorsTest {

    private static final Path RESOURCES = Path.of("..", "jauswertung-files", "src", "main", "resources");
    private static final Path MODULES = Path.of("..");
    private static final Pattern LOOKUP = Pattern.compile("get(?:Feature|Plugin)\\(\\s*\"([^\"]+)\"");

    @Test
    void jauswertungDescriptorsAreConsistent() throws Exception {
        assertEquals(List.of(), problems(RESOURCES.resolve("plugins")));
    }

    @Test
    void jteamsDescriptorsAreConsistent() throws Exception {
        assertEquals(List.of(), problems(RESOURCES.resolve("plugins-mmm")));
    }

    @Test
    void veranstaltungswertungDescriptorsAreConsistent() throws Exception {
        assertEquals(List.of(), problems(RESOURCES.resolve("plugins-veranstaltung")));
    }

    @Test
    void brokenDescriptorsAreReported() throws Exception {
        assertEquals(List.of("broken.plugin: class de.df.jauswertung.gui.plugins.DoesNotExist cannot be loaded",
                "broken.plugin: dependency de.df.jauswertung.missing is not installed"),
                problems(Path.of("src", "test", "resources", "broken-plugins")));
    }

    private record Descriptor(String name, PluginData plugin) {
    }

    private static List<String> problems(Path directory) throws IOException, FormatErrorException {
        List<Descriptor> descriptors = read(directory);
        Set<String> ids = new HashSet<>();
        List<String> problems = new ArrayList<>();
        for (Descriptor descriptor : descriptors) {
            if (!ids.add(descriptor.plugin().getId())) {
                problems.add(descriptor.name() + ": id " + descriptor.plugin().getId() + " is used twice");
            }
        }
        for (Descriptor descriptor : descriptors) {
            String name = descriptor.name();
            PluginData plugin = descriptor.plugin();
            checkClass(plugin, name, problems);
            Set<String> declared = new HashSet<>();
            declared.add(plugin.getId());
            for (Dependency dependency : plugin.getDependencies()) {
                declared.add(dependency.getPluginname());
                if (!dependency.isOptional() && !ids.contains(dependency.getPluginname())) {
                    problems.add(name + ": dependency " + dependency.getPluginname() + " is not installed");
                }
            }
            for (String lookup : lookups(plugin.getClassname())) {
                if (!declared.contains(lookup)) {
                    problems.add(name + ": looks up " + lookup + " without declaring it");
                }
            }
        }
        return problems;
    }

    private static List<Descriptor> read(Path directory) throws IOException, FormatErrorException {
        List<Descriptor> descriptors = new ArrayList<>();
        for (Path file : descriptorFiles(directory)) {
            descriptors.add(new Descriptor(file.getFileName().toString(), PluginXMLReader.readPluginXML(file.toString())));
        }
        return descriptors;
    }

    private static List<Path> descriptorFiles(Path directory) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(f -> f.getFileName().toString().endsWith(".plugin"))
                    .filter(f -> !f.getFileName().toString().startsWith("#")).sorted().toList();
        }
    }

    private static void checkClass(PluginData plugin, String name, List<String> problems) {
        try {
            Class<?> type = Class.forName(plugin.getClassname(), false, PluginDescriptorsTest.class.getClassLoader());
            if (!IFeature.class.isAssignableFrom(type)) {
                problems.add(name + ": class " + plugin.getClassname() + " is no plugin");
            }
        } catch (ClassNotFoundException e) {
            problems.add(name + ": class " + plugin.getClassname() + " cannot be loaded");
        }
    }

    private static List<String> lookups(String classname) throws IOException {
        Optional<Path> source = sourceOf(classname);
        if (source.isEmpty()) {
            return List.of();
        }
        List<String> ids = new ArrayList<>();
        Matcher matcher = LOOKUP.matcher(Files.readString(source.get()));
        while (matcher.find()) {
            ids.add(matcher.group(1));
        }
        return ids;
    }

    private static Optional<Path> sourceOf(String classname) throws IOException {
        Path relative = Path.of("src", "main", "java", classname.replace('.', '/') + ".java");
        try (Stream<Path> modules = Files.list(MODULES)) {
            return modules.map(m -> m.resolve(relative)).filter(Files::isRegularFile).findFirst();
        }
    }
}
