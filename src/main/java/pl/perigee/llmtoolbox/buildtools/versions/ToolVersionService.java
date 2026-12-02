package pl.perigee.llmtoolbox.buildtools.versions;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import pl.perigee.llmtoolbox.execution.ExecutionResponse;
import pl.perigee.llmtoolbox.execution.Executor;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ToolVersionService {

    @Inject
    Executor executor;

    private static final String[] TOOLS = {"mvn", "docker", "git", "gradle", "cmake", "java"};

    public List<ToolVersion> checkAll() {
        List<ToolVersion> results = new ArrayList<>(TOOLS.length);
        for (String tool : TOOLS) {
            results.add(check(tool));
        }
        return results;
    }

    public ToolVersion check(String tool) {
        ToolVersion result = new ToolVersion();
        result.tool = tool;

        // Resolve the binary through PATH first. A missing tool is a found=false row, not an error.
        ExecutionResponse which = executor.execute("command -v " + tool + " 2>/dev/null");
        String path = (which.stdout != null && !which.stdout.isBlank()) ? which.stdout.trim() : null;
        if (path == null) {
            result.found = false;
            result.error = tool + " not found on PATH";
            return result;
        }

        result.found = true;
        result.path = path;

        ExecutionResponse v = executor.execute(versionCommand(tool));
        String raw = (v.stdout != null && !v.stdout.isBlank()) ? v.stdout : v.stderr;
        result.rawVersion = raw;
        result.parsedVersion = VersionParser.parse(tool, raw);
        if (result.parsedVersion == null) {
            result.error = "could not parse version from output";
        }
        return result;
    }

    private String versionCommand(String tool) {
        switch (tool) {
            case "mvn":    return "mvn -v";
            case "docker": return "docker -v";
            case "git":    return "git --version";
            case "gradle": return "gradle --version";
            case "cmake":  return "cmake --version";
            case "java":   return "java -version 2>&1"; // java writes to stderr
            default:       throw new IllegalArgumentException("unknown tool: " + tool);
        }
    }
}
