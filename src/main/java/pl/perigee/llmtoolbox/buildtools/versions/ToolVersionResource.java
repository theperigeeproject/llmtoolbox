package pl.perigee.llmtoolbox.buildtools.versions;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import pl.perigee.llmtoolbox.buildtools.LogToolCall;
import pl.perigee.llmtoolbox.llm.ToolBean;

import java.util.List;

@Path("/api/tools/devops/versions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@LogToolCall
public class ToolVersionResource implements ToolBean {

    @Inject
    ToolVersionService service;

    @Operation(
            operationId = "devops_tools_versions_all",
            summary = "Reports the resolved path and version of every toolchain binary the app can drive (mvn, docker, git, gradle, cmake, java). A missing tool is a found=false row, not an error."
    )
    @POST
    @Path("/all")
    public List<ToolVersion> all() {
        return service.checkAll();
    }

    @Operation(operationId = "devops_tools_version_mvn", summary = "Reports the resolved path and version of the mvn binary")
    @POST
    @Path("/mvn")
    public ToolVersion mvn() { return service.check("mvn"); }

    @Operation(operationId = "devops_tools_version_docker", summary = "Reports the resolved path and version of the docker binary")
    @POST
    @Path("/docker")
    public ToolVersion docker() { return service.check("docker"); }

    @Operation(operationId = "devops_tools_version_git", summary = "Reports the resolved path and version of the git binary")
    @POST
    @Path("/git")
    public ToolVersion git() { return service.check("git"); }

    @Operation(operationId = "devops_tools_version_gradle", summary = "Reports the resolved path and version of the gradle binary")
    @POST
    @Path("/gradle")
    public ToolVersion gradle() { return service.check("gradle"); }

    @Operation(operationId = "devops_tools_version_cmake", summary = "Reports the resolved path and version of the cmake binary")
    @POST
    @Path("/cmake")
    public ToolVersion cmake() { return service.check("cmake"); }

    @Operation(operationId = "devops_tools_version_java", summary = "Reports the resolved path and version of the java binary")
    @POST
    @Path("/java")
    public ToolVersion java() { return service.check("java"); }
}
