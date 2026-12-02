package pl.perigee.llmtoolbox.buildtools.git;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class GitSubmoduleTest {

    @Inject
    GitSubmoduleResource resource;

    private Path subRepo;   // the inner repo used as the submodule
    private Path superRepo; // the superproject that hosts the submodule

    @BeforeEach
    void setUp() throws Exception {
        Path base = Path.of(System.getProperty("user.dir"));
        subRepo = Files.createTempDirectory(base, "git-submodule-inner-");
        superRepo = Files.createTempDirectory(base, "git-submodule-outer-");

        // inner repo
        git(subRepo, "git init -b main");
        git(subRepo, "git config user.email test@test.com");
        git(subRepo, "git config user.name Test");
        Files.writeString(subRepo.resolve("inner.txt"), "inner\n");
        git(subRepo, "git add inner.txt");
        git(subRepo, "git commit -m inner");

        // superproject
        git(superRepo, "git init -b main");
        git(superRepo, "git config user.email test@test.com");
        git(superRepo, "git config user.name Test");
        Files.writeString(superRepo.resolve("outer.txt"), "outer\n");
        git(superRepo, "git add outer.txt");
        git(superRepo, "git commit -m outer");

        // add the submodule (local path; protocol.file.allow for git >= 2.38)
        git(superRepo, "git -c protocol.file.allow=always submodule add " + subRepo + " sub");
        git(superRepo, "git commit -m 'add submodule'");
    }

    @AfterEach
    void tearDown() throws Exception {
        deleteRecursively(subRepo);
        deleteRecursively(superRepo);
    }

    // ── helpers ──────────────────────────────────────────────

    private void git(Path dir, String cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("sh", "-c", cmd);
        pb.directory(dir.toFile());
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes());
        String err = new String(p.getErrorStream().readAllBytes());
        int rc = p.waitFor();
        if (rc != 0) {
            throw new RuntimeException("cmd failed (rc=" + rc + "): " + cmd + "\nstdout: " + out + "\nstderr: " + err);
        }
    }

    private void deleteRecursively(Path dir) throws Exception {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        Files.walk(dir)
                .sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(f -> {
                    f.setWritable(true);
                    f.delete();
                });
    }

    private GitSubmoduleRemoveRequest removeReq(String submodule, boolean confirm) {
        GitSubmoduleRemoveRequest req = new GitSubmoduleRemoveRequest();
        req.path = superRepo.toString();
        req.submodule = submodule;
        req.confirm = confirm;
        return req;
    }

    // ── remove ───────────────────────────────────────────────

    @Test
    void removeRegisteredSubmodule() throws Exception {
        var resp = resource.remove(removeReq("sub", true));
        assertEquals(0, resp.exitCode, "remove failed: " + resp.stdout + " | " + resp.stderr);

        // Working tree entry is gone.
        assertFalse(Files.exists(superRepo.resolve("sub")), "submodule working dir should be removed");
        // The cached clone under .git/modules is gone.
        assertFalse(Files.exists(superRepo.resolve(".git/modules/sub")), ".git/modules/sub should be removed");
        // git no longer lists it.
        String status = gitOutput(superRepo, "git submodule status");
        assertFalse(status.contains("sub"), "git submodule status should not list 'sub': " + status);
    }

    @Test
    void removeRefusesNonRegisteredPath() {
        assertThrows(IllegalArgumentException.class, () -> resource.remove(removeReq("src", true)));
    }

    @Test
    void removeRequiresConfirm() {
        assertThrows(IllegalArgumentException.class, () -> resource.remove(removeReq("sub", false)));
    }

    // ── list ─────────────────────────────────────────────────

    @Test
    void listShowsRegisteredSubmodule() throws Exception {
        GitPathRequest req = new GitPathRequest();
        req.path = superRepo.toString();
        var resp = resource.list(req);
        assertEquals(0, resp.exitCode);
        assertTrue(resp.stdout.contains("sub"), "list should show 'sub': " + resp.stdout);
    }

    private String gitOutput(Path dir, String cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder("sh", "-c", cmd);
        pb.directory(dir.toFile());
        Process p = pb.start();
        String out = new String(p.getInputStream().readAllBytes());
        p.getErrorStream().readAllBytes();
        p.waitFor();
        return out;
    }
}
