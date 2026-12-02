package pl.perigee.llmtoolbox.fstools.info;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import pl.perigee.llmtoolbox.execution.ExecutionResponse;
import pl.perigee.llmtoolbox.execution.Executor;
import org.eclipse.microprofile.openapi.annotations.Operation;
import pl.perigee.llmtoolbox.llm.ToolBean;

@Path("/api/tools/fs/lsblk")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class LsblkResource implements ToolBean {

    @Inject
    Executor executor;

    @Operation(
            operationId = "fs_lsblk",
            summary = "Lists block devices along with filesystem and mount info via `lsblk -f`"
    )
    @POST
    @Path("/execute")
    public ExecutionResponse execute(LsblkRequestDto request) {
        return executor.execute("lsblk -f");
    }
}
