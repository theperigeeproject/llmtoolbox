package pl.perigee.llmtoolbox.buildtools.versions;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts a clean dotted version string from the raw output of each toolchain
 * binary, and compares versions structurally (numeric, not lexicographic).
 */
public final class VersionParser {

    private VersionParser() {}

    private static final Pattern MAVEN  = Pattern.compile("Apache Maven\\s+(\\d+(?:\\.\\d+)+)");
    private static final Pattern DOCKER = Pattern.compile("Docker version\\s+(\\d+(?:\\.\\d+)+)");
    private static final Pattern GIT    = Pattern.compile("git version\\s+(\\d+(?:\\.\\d+)+)");
    private static final Pattern GRADLE = Pattern.compile("(?m)^Gradle\\s+(\\d+(?:\\.\\d+)+)");
    private static final Pattern CMAKE  = Pattern.compile("cmake version\\s+(\\d+(?:\\.\\d+)+)");
    private static final Pattern JAVA   = Pattern.compile("(?:openjdk|java) version\\s+\"([^\"]+)\"");

    public static String parse(String tool, String output) {
        if (output == null || output.isBlank()) {
            return null;
        }
        switch (tool) {
            case "mvn":    return match(MAVEN, output);
            case "docker": return match(DOCKER, output);
            case "git":    return match(GIT, output);
            case "gradle": return match(GRADLE, output);
            case "cmake":  return match(CMAKE, output);
            case "java":   return normalizeJava(match(JAVA, output));
            default:       return null;
        }
    }

    private static String match(Pattern pattern, String output) {
        Matcher m = pattern.matcher(output);
        return m.find() ? m.group(1) : null;
    }

    /** "1.8.0_371" -> "1.8.0.371" so the comparator treats update/build as a component. */
    private static String normalizeJava(String version) {
        return version == null ? null : version.replace('_', '.');
    }

    /**
     * Structural numeric comparison: 4.10 &gt; 4.9, 1.8.0.371 &gt; 1.8.0.9.
     * Missing components compare as 0; trailing non-numeric junk is ignored.
     * Returns negative / zero / positive as a &lt; / == / &gt; b.
     */
    public static int compare(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int va = i < pa.length ? component(pa[i]) : 0;
            int vb = i < pb.length ? component(pb[i]) : 0;
            if (va != vb) {
                return Integer.compare(va, vb);
            }
        }
        return 0;
    }

    /** Leading integer of a component; non-numeric remainder (e.g. "0" in "0_371", "rc1") is ignored. */
    private static int component(String part) {
        int value = 0;
        int i = 0;
        while (i < part.length() && Character.isDigit(part.charAt(i))) {
            value = value * 10 + (part.charAt(i) - '0');
            i++;
        }
        return value;
    }
}
