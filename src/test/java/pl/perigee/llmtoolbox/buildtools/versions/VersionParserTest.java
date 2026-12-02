package pl.perigee.llmtoolbox.buildtools.versions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VersionParserTest {

    @Test
    void mavenFirstLine() {
        String out = "Apache Maven 3.9.9 (redhat) \nMaven home: /usr/share/maven\nJava version: 17.0.9\n";
        assertEquals("3.9.9", VersionParser.parse("mvn", out));
    }

    @Test
    void dockerCommaBuild() {
        assertEquals("29.1.3", VersionParser.parse("docker", "Docker version 29.1.3, build f23f8a7"));
    }

    @Test
    void gitSimple() {
        assertEquals("2.43.0", VersionParser.parse("git", "git version 2.43.0"));
    }

    @Test
    void gradleMultiline() {
        String out = "\nGradle 8.10.2\n------------------------------------------------------------\nBuild time: ...\nKotlin: 2.0.21\n";
        assertEquals("8.10.2", VersionParser.parse("gradle", out));
    }

    @Test
    void cmakeSimple() {
        assertEquals("3.28.3", VersionParser.parse("cmake", "cmake version 3.28.3"));
    }

    @Test
    void javaStderrOpenjdk() {
        assertEquals("17.0.9", VersionParser.parse("java", "openjdk version \"17.0.9\" 2023-10-17 LTS"));
    }

    @Test
    void javaStderrLegacyUnderscore() {
        assertEquals("1.8.0.371", VersionParser.parse("java", "java version \"1.8.0_371\""));
    }

    @Test
    void notFoundReturnsNull() {
        assertNull(VersionParser.parse("mvn", ""));
        assertNull(VersionParser.parse("mvn", null));
        assertNull(VersionParser.parse("git", "some unrelated output"));
        assertNull(VersionParser.parse("unknown-tool", "whatever 1.2.3"));
    }

    @Test
    void structuralComparison() {
        assertTrue(VersionParser.compare("4.10", "4.9") > 0);
        assertTrue(VersionParser.compare("4.9", "4.10") < 0);
        assertTrue(VersionParser.compare("1.8.0.371", "1.8.0.9") > 0);
        assertTrue(VersionParser.compare("2.0", "10.0") < 0);
        assertEquals(0, VersionParser.compare("3.9.9", "3.9.9"));
        assertEquals(0, VersionParser.compare("3.9", "3.9.0"));
    }
}
