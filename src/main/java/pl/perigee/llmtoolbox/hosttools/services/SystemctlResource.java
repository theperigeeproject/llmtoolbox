package pl.perigee.llmtoolbox.hosttools.services;

import pl.perigee.llmtoolbox.execution.ExecutionResponse;
import pl.perigee.llmtoolbox.execution.Executor;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import pl.perigee.llmtoolbox.llm.ToolBean;

@Path("/api/tools/host/services")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SystemctlResource implements ToolBean {

    @Inject
    Executor executor;

    @Operation(
            operationId = "host_services_running",
            summary = "Lists active running systemd service units"
    )
    @POST
    @Path("/running")
    public ExecutionResponse running(ServiceRequestDto request) {
        return executor.execute("systemctl list-units --type=service --state=running --no-pager");
    }

    @Operation(
            operationId = "host_services_failed",
            summary = "Lists failed systemd units"
    )
    @POST
    @Path("/failed")
    public ExecutionResponse failed(ServiceRequestDto request) {
        return executor.execute("systemctl list-units --failed --no-pager");
    }
}
