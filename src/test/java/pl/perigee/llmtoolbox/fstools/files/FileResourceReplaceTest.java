package pl.perigee.llmtoolbox.fstools.files;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import pl.perigee.llmtoolbox.execution.ExecutionResponse;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class FileResourceReplaceTest {

    @Inject
    FileResource resource;

    /** Writes content to a fresh file under the project dir (the test allowed-root is ${user.dir}). */
    private Path write(String content) throws IOException {
        Path dir = Path.of(System.getProperty("user.dir"))
                .resolve("target")
                .resolve("replace-tests");
        Files.createDirectories(dir);
        Path file = dir.resolve("test-" + System.nanoTime() + ".txt");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    private String read(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    // ── literal replace ──────────────────────────────────────────────

    @Test
    void replaceCountsSingleOccurrence() throws IOException {
        Path file = write("alpha / beta / alpha\nsecond line\n");

        ReplaceFileRequestDto dto = new ReplaceFileRequestDto();
        dto.path = file.toString();
        dto.search = "beta";
        dto.replacement = "gamma";

        ExecutionResponse r = resource.replace(dto);

        assertEquals(0, r.exitCode);
        assertTrue(r.stdout.contains("1 replacement(s)"), "stdout=" + r.stdout);
        assertTrue(r.stdout.contains("line 1: alpha / gamma / alpha"), "stdout=" + r.stdout);
        assertEquals("alpha / gamma / alpha\nsecond line\n", read(file));
    }

    @Test
    void replaceCountsMultipleOccurrences() throws IOException {
        Path file = write("alpha / beta / alpha\n");

        ReplaceFileRequestDto dto = new ReplaceFileRequestDto();
        dto.path = file.toString();
        dto.search = "alpha";
        dto.replacement = "XXX";

        ExecutionResponse r = resource.replace(dto);

        assertEquals(0, r.exitCode);
        assertTrue(r.stdout.contains("2 replacement(s)"), "stdout=" + r.stdout);
        assertEquals("XXX / beta / XXX\n", read(file));
    }

    @Test
    void replaceZeroMatchesIsErrorByDefault() throws IOException {
        Path file = write("alpha / beta\n");
        String before = read(file);

        ReplaceFileRequestDto dto = new ReplaceFileRequestDto();
        dto.path = file.toString();
        dto.search = "gamma-not-there";
        dto.replacement = "x";

        ExecutionResponse r = resource.replace(dto);

        assertEquals(1, r.exitCode);
        assertTrue(r.stderr.contains("0 matches"), "stderr=" + r.stderr);
        assertEquals(before, read(file), "file must not be modified on a no-op error");
    }

    @Test
    void replaceZeroMatchesWithRequiredFalseIsNoOp() throws IOException {
        Path file = write("alpha / beta\n");
        String before = read(file);

        ReplaceFileRequestDto dto = new ReplaceFileRequestDto();
        dto.path = file.toString();
        dto.search = "gamma-not-there";
        dto.replacement = "x";
        dto.required = false;

        ExecutionResponse r = resource.replace(dto);

        assertEquals(0, r.exitCode);
        assertTrue(r.stdout.contains("0 replacements"), "stdout=" + r.stdout);
        assertEquals(before, read(file), "file must be unchanged");
    }

    @Test
    void replaceEmptySearchIsRejected() throws IOException {
        Path file = write("anything\n");

        ReplaceFileRequestDto dto = new ReplaceFileRequestDto();
        dto.path = file.toString();
        dto.search = "";
        dto.replacement = "x";

        ExecutionResponse r = resource.replace(dto);

        assertEquals(1, r.exitCode);
    }

    // ── regex replace ────────────────────────────────────────────────

    @Test
    void replaceRegexCountsAndReportsFirstLine() throws IOException {
        Path file = write("foo123 foo456\nbar\n");

        ReplaceRegexFileRequestDto dto = new ReplaceRegexFileRequestDto();
        dto.path = file.toString();
        dto.pattern = "foo\\d+";
        dto.replacement = "F";

        ExecutionResponse r = resource.replaceRegex(dto);

        assertEquals(0, r.exitCode);
        assertTrue(r.stdout.contains("2 replacement(s)"), "stdout=" + r.stdout);
        assertTrue(r.stdout.contains("line 1: F F"), "stdout=" + r.stdout);
        assertEquals("F F\nbar\n", read(file));
    }

    @Test
    void replaceRegexZeroMatchesIsErrorByDefault() throws IOException {
        Path file = write("foo\n");
        String before = read(file);

        ReplaceRegexFileRequestDto dto = new ReplaceRegexFileRequestDto();
        dto.path = file.toString();
        dto.pattern = "zzz";
        dto.replacement = "x";

        ExecutionResponse r = resource.replaceRegex(dto);

        assertEquals(1, r.exitCode);
        assertTrue(r.stderr.contains("0 matches"), "stderr=" + r.stderr);
        assertEquals(before, read(file));
    }

    @Test
    void replaceRegexZeroMatchesWithRequiredFalseIsNoOp() throws IOException {
        Path file = write("foo\n");
        String before = read(file);

        ReplaceRegexFileRequestDto dto = new ReplaceRegexFileRequestDto();
        dto.path = file.toString();
        dto.pattern = "zzz";
        dto.replacement = "x";
        dto.required = false;

        ExecutionResponse r = resource.replaceRegex(dto);

        assertEquals(0, r.exitCode);
        assertTrue(r.stdout.contains("0 replacements"), "stdout=" + r.stdout);
        assertEquals(before, read(file));
    }
}
