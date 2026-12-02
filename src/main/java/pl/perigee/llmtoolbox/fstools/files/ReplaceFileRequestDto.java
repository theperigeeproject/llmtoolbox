package pl.perigee.llmtoolbox.fstools.files;

public class ReplaceFileRequestDto {
    public String path;
    public String search;
    public String replacement;

    /**
     * When true (default), zero matches is an error (exitCode 1).
     * Set false to allow a deliberately idempotent no-op edit.
     */
    public boolean required = true;
}
