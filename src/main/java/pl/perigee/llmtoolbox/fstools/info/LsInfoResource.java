package pl.perigee.llmtoolbox.fstools.info;

import pl.perigee.llmtoolbox.execution.ExecutionResponse;
import pl.perigee.llmtoolbox.execution.Executor;
import pl.perigee.llmtoolbox.execution.ToolSupport;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import pl.perigee.llmtoolbox.llm.ToolBean;

@Path("/api/tools/fs/ls-info")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class LsInfoResource extends FsResourceSupport implements ToolBean {

    @Inject
    Executor executor;

    @Operation(
            operationId = "fs_ls_info",
            summary = "Returns a detailed `ls -la` listing for a path inside the allowed root"
    )
    @POST
    @Path("/execute")
    public ExecutionResponse execute(LsInfoRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }

        String path = normalizePath(request.path);

        String command = "ls -la -- " + ToolSupport.shellQuote(path);

        return executor.execute(command);
    }
}
