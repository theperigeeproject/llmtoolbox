package pl.perigee.llmtoolbox.buildtools.git;

import pl.perigee.llmtoolbox.buildtools.LogToolCall;
import pl.perigee.llmtoolbox.execution.ExecutionResponse;
import pl.perigee.llmtoolbox.execution.Executor;
import pl.perigee.llmtoolbox.execution.ToolSupport;
import pl.perigee.llmtoolbox.fstools.info.FsResourceSupport;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import pl.perigee.llmtoolbox.llm.ToolBean;

@Path("/api/tools/devops/git/submodule")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@LogToolCall
public class GitSubmoduleResource extends FsResourceSupport implements ToolBean {

    @Inject
    Executor executor;

    @Inject
    GitLockService lock;

    @Operation(
            operationId = "devops_git_submodule_list",
            summary = "Runs `git submodule status` — prints SHA, path, and a leading - / + / U marker per entry"
    )
    @POST
    @Path("/list")
    public ExecutionResponse list(GitPathRequest request) throws Exception {
        validatePath(request.path);
        return runInRepo(request.path, "git submodule status");
    }

    @Operation(
            operationId = "devops_git_submodule_add",
            summary = "Runs `git submodule add [--branch <branch>] <url> [path]` — url is required"
    )
    @POST
    @Path("/add")
    public ExecutionResponse add(GitSubmoduleAddRequest request) throws Exception {
        validatePath(request.path);
        if (request.url == null || request.url.isBlank()) {
            throw new IllegalArgumentException("url is required");
        }

        StringBuilder cmd = new StringBuilder("git submodule add");
        if (request.branch != null && !request.branch.isBlank()) {
            cmd.append(" --branch ").append(ToolSupport.shellQuote(request.branch));
        }
        cmd.append(" ").append(ToolSupport.shellQuote(request.url));
        if (request.submodule != null && !request.submodule.isBlank()) {
            cmd.append(" ").append(ToolSupport.shellQuote(request.submodule));
        }
        return runInRepo(request.path, cmd.toString());
    }

    @Operation(
            operationId = "devops_git_submodule_init",
            summary = "Runs `git submodule init`"
    )
    @POST
    @Path("/init")
    public ExecutionResponse init(GitPathRequest request) throws Exception {
        validatePath(request.path);
        return runInRepo(request.path, "git submodule init");
    }

    @Operation(
            operationId = "devops_git_submodule_update",
            summary = "Runs `git submodule update [--init] [--recursive] [--remote]`"
    )
    @POST
    @Path("/update")
    public ExecutionResponse update(GitSubmoduleUpdateRequest request) throws Exception {
        validatePath(request.path);
        StringBuilder cmd = new StringBuilder("git submodule update");
        if (request.init) cmd.append(" --init");
        if (request.recursive) cmd.append(" --recursive");
        if (request.remote) cmd.append(" --remote");
        return runInRepo(request.path, cmd.toString());
    }

    @Operation(
            operationId = "devops_git_submodule_sync",
            summary = "Runs `git submodule sync [--recursive]`"
    )
    @POST
    @Path("/sync")
    public ExecutionResponse sync(GitSubmoduleSyncRequest request) throws Exception {
        validatePath(request.path);
        StringBuilder cmd = new StringBuilder("git submodule sync");
        if (request.recursive) cmd.append(" --recursive");
        return runInRepo(request.path, cmd.toString());
    }

    @Operation(
            operationId = "devops_git_submodule_deinit",
            summary = "Runs `git submodule deinit [-f] [path]` — the force flag matters: without it git refuses on a dirty tree"
    )
    @POST
    @Path("/deinit")
    public ExecutionResponse deinit(GitSubmoduleDeinitRequest request) throws Exception {
        validatePath(request.path);
        StringBuilder cmd = new StringBuilder("git submodule deinit");
        if (request.force) cmd.append(" -f");
        if (request.submodule != null && !request.submodule.isBlank()) {
            cmd.append(" -- ").append(ToolSupport.shellQuote(request.submodule));
        }
        return runInRepo(request.path, cmd.toString());
    }

    @Operation(
            operationId = "devops_git_submodule_remove",
            summary = "Removes a registered submodule: `git submodule deinit -f -- <path>` then `git rm -f <path>` then `rm -rf .git/modules/<path>`. DESTRUCTIVE in working tree, index, and .git/modules. Requires confirm=true; refuses if the path is not a registered submodule."
    )
    @POST
    @Path("/remove")
    public ExecutionResponse remove(GitSubmoduleRemoveRequest request) throws Exception {
        validatePath(request.path);
        if (request.submodule == null || request.submodule.isBlank()) {
            throw new IllegalArgumentException("submodule is required");
        }
        if (!Boolean.TRUE.equals(request.confirm)) {
            throw new IllegalArgumentException("confirm=true is required for this destructive operation");
        }

        String path = normalizePath(request.path);
        String sub = ToolSupport.shellQuote(request.submodule);

        // Guard: refuse unless the path is a registered submodule, so a typo cannot delete a real file.
        ExecutionResponse status = lock.runLocked(() -> executor.execute(
                "cd -- " + ToolSupport.shellQuote(path) + " && git submodule status -- " + sub));
        if (status.stdout == null || status.stdout.isBlank()) {
            throw new IllegalArgumentException("'" + request.submodule + "' is not a registered submodule in this repo");
        }

        String cmd = "cd -- " + ToolSupport.shellQuote(path)
                + " && git submodule deinit -f -- " + sub
                + " && git rm -f " + sub
                + " && rm -rf .git/modules/" + sub;
        return lock.runLocked(() -> executor.execute(cmd));
    }

    private ExecutionResponse runInRepo(String rawPath, String gitCommand) throws Exception {
        String path = normalizePath(rawPath);
        String command = "cd -- " + ToolSupport.shellQuote(path) + " && " + gitCommand;
        return lock.runLocked(() -> executor.execute(command));
    }

    private void validatePath(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("path is required");
        }
    }
}
