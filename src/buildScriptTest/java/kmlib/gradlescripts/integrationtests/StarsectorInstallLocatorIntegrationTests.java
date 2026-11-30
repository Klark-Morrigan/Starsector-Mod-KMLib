package kmlib.gradlescripts.integrationtests;

import org.gradle.testkit.runner.BuildResult;
import org.gradle.testkit.runner.GradleRunner;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the install locator against a real Gradle build, because that is the only place its
 * answers exist: the script is Groovy evaluated against a project, so nothing it decides can be
 * reached without a project to evaluate it on.
 *
 * <p>Each case stands up a throwaway install tree and a one-file build that applies the locator and
 * prints what it found. What is being checked is the shape of the answers - the resolution order of
 * the install root, and the depth of the mod scan - since both are silent when wrong: a build
 * pointed at the wrong root compiles nothing, and a scan at the wrong depth returns an empty
 * collection that reads exactly like an uninstalled mod.
 */
final class StarsectorInstallLocatorIntegrationTests {

    private static final String LOCATOR_SCRIPT =
        new File("gradle/starsector-install-locator.gradle")
            .getAbsolutePath();

    /**
     * Writes a build that applies the locator and prints one line per located value, so a case can
     * assert on the answer rather than on a task's side effect.
     */
    private static void writeLocatorProbeProject(Path projectDirectory)
            throws IOException {

        Files.writeString(
            projectDirectory.resolve("settings.gradle"),
            "rootProject.name = 'probe'");

        Files.writeString(
            projectDirectory.resolve("build.gradle"),
            String.join(
                "\n",
                "apply from: '" + LOCATOR_SCRIPT.replace('\\', '/') + "'",
                "tasks.register('printLocated') {",
                "    doLast {",
                "        println 'root=' + starsectorRoot",
                "        println 'coreJar=' + resolveCoreJarFile('json.jar')",
                "        println 'modJar=' + resolveModJarFile('lunalib', 'LunaLib.jar')",
                "        println 'modFile=' + resolveModFile('lunalib', 'mod_info.json')",
                "        println 'foundModJars=' + findModJars('Found.jar').files.size()",
                "    }",
                "}"));
    }

    private static BuildResult runProbe(Path projectDirectory, String installRoot) {

        return GradleRunner
            .create()
            .withProjectDir(projectDirectory.toFile())
            .withArguments("-q", "printLocated", "-PstarsectorRoot=" + installRoot)
            .build();
    }

    @Nested
    final class ResolveInstallRoot {

        @Test
        void resolvesTheRootFromTheProjectProperty(@TempDir Path workspace)
                throws IOException {

            // ARRANGE
            var projectDirectory = Files.createDirectories(workspace.resolve("probe"));
            var installRoot = Files.createDirectories(workspace.resolve("install"));

            writeLocatorProbeProject(projectDirectory);

            var expectedLine = "root=" + installRoot;

            // ACT
            var actualResult = runProbe(projectDirectory, installRoot.toString());

            // ASSERT
            assertThat(actualResult.getOutput())
                .contains(expectedLine);
        }
    }

    @Nested
    final class ResolveCoreJarFile {

        @Test
        void composesTheCoreJarPathUnderStarsectorCore(@TempDir Path workspace)
                throws IOException {

            // ARRANGE
            var projectDirectory = Files.createDirectories(workspace.resolve("probe"));
            var installRoot = Files.createDirectories(workspace.resolve("install"));

            writeLocatorProbeProject(projectDirectory);

            var expectedLine = "coreJar=" + installRoot
                .resolve("starsector-core")
                .resolve("json.jar");

            // ACT
            var actualResult = runProbe(projectDirectory, installRoot.toString());

            // ASSERT
            assertThat(actualResult.getOutput())
                .contains(expectedLine);
        }
    }

    @Nested
    final class ResolveModJarFile {

        @Test
        void composesTheModJarPathUnderTheNamedModFolder(@TempDir Path workspace)
                throws IOException {

            // ARRANGE
            var projectDirectory = Files.createDirectories(workspace.resolve("probe"));
            var installRoot = Files.createDirectories(workspace.resolve("install"));

            writeLocatorProbeProject(projectDirectory);

            var expectedLine = "modJar=" + installRoot
                .resolve("mods")
                .resolve("lunalib")
                .resolve("jars")
                .resolve("LunaLib.jar");

            // ACT
            var actualResult = runProbe(projectDirectory, installRoot.toString());

            // ASSERT
            assertThat(actualResult.getOutput())
                .contains(expectedLine);
        }
    }

    @Nested
    final class ResolveModFile {

        @Test
        void composesTheFilePathUnderTheNamedModFolder(@TempDir Path workspace)
                throws IOException {

            // ARRANGE
            var projectDirectory = Files.createDirectories(workspace.resolve("probe"));
            var installRoot = Files.createDirectories(workspace.resolve("install"));

            writeLocatorProbeProject(projectDirectory);

            var expectedLine = "modFile=" + installRoot
                .resolve("mods")
                .resolve("lunalib")
                .resolve("mod_info.json");

            // ACT
            var actualResult = runProbe(projectDirectory, installRoot.toString());

            // ASSERT
            assertThat(actualResult.getOutput())
                .contains(expectedLine);
        }
    }

    @Nested
    final class FindModJars {

        /** Creates an empty file at the given path, which is all the scan's isFile() test reads. */
        private void writeJarFile(Path jarFile)
                throws IOException {

            Files.createDirectories(jarFile.getParent());
            Files.writeString(jarFile, "");
        }

        // A version-stamped folder name, the case the scan exists for.
        @Test
        void findsAModJarInAnyModFolder(@TempDir Path workspace)
                throws IOException {

            // ARRANGE
            var projectDirectory = Files.createDirectories(workspace.resolve("probe"));
            var installRoot = workspace.resolve("install");

            writeJarFile(installRoot.resolve("mods/Nexerelin-0.12.0a/jars/Found.jar"));
            writeLocatorProbeProject(projectDirectory);

            var expectedLine = "foundModJars=1";

            // ACT
            var actualResult = runProbe(projectDirectory, installRoot.toString());

            // ASSERT
            assertThat(actualResult.getOutput())
                .contains(expectedLine);
        }

        @Test
        void findsNoModJarWhenNoModShipsIt(@TempDir Path workspace)
                throws IOException {

            // ARRANGE
            var projectDirectory = Files.createDirectories(workspace.resolve("probe"));
            var installRoot = workspace.resolve("install");

            writeJarFile(installRoot.resolve("mods/SomeMod/jars/Other.jar"));
            writeLocatorProbeProject(projectDirectory);

            var expectedLine = "foundModJars=0";

            // ACT
            var actualResult = runProbe(projectDirectory, installRoot.toString());

            // ASSERT
            assertThat(actualResult.getOutput())
                .contains(expectedLine);
        }

        /**
         * The one-level depth is the whole point of the scan: a recursive walk of a modded install
         * costs seconds per snapshot, so a jar buried deeper has to stay unfound rather than
         * quietly widen the search.
         */
        @Test
        void findsNoModJarWhenNestedDeeperThanOneFolder(@TempDir Path workspace)
                throws IOException {

            // ARRANGE
            var projectDirectory = Files.createDirectories(workspace.resolve("probe"));
            var installRoot = workspace.resolve("install");

            writeJarFile(installRoot.resolve("mods/SomeMod/nested/jars/Found.jar"));
            writeLocatorProbeProject(projectDirectory);

            var expectedLine = "foundModJars=0";

            // ACT
            var actualResult = runProbe(projectDirectory, installRoot.toString());

            // ASSERT
            assertThat(actualResult.getOutput())
                .contains(expectedLine);
        }

        @Test
        void findsNoModJarWhenTheInstallHasNoModsFolder(@TempDir Path workspace)
                throws IOException {

            // ARRANGE
            var projectDirectory = Files.createDirectories(workspace.resolve("probe"));
            var installRoot = Files.createDirectories(workspace.resolve("install"));

            writeLocatorProbeProject(projectDirectory);

            var expectedLine = "foundModJars=0";

            // ACT
            var actualResult = runProbe(projectDirectory, installRoot.toString());

            // ASSERT
            assertThat(actualResult.getOutput())
                .contains(expectedLine);
        }
    }
}
