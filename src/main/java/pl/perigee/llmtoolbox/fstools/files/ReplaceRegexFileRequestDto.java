package pl.perigee.llmtoolbox.fstools.files;

public class ReplaceRegexFileRequestDto {
    public String path;
    public String pattern;
    public String replacement;

    /**
     * When true (default), zero matches is an error (exitCode 1).
     * Set false to allow a deliberately idempotent no-op edit.
     */
    public boolean required = true;
}
