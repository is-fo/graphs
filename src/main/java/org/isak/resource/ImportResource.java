package org.isak.resource;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.logging.Log;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.context.ManagedExecutor;
import org.eclipse.microprofile.context.ThreadContext;
import org.isak.dto.BasAccountDto;
import org.isak.service.ImportOrchestratorService;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Path("/api/import")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ImportResource {

    @Inject
    ImportOrchestratorService importService;

    @Inject
    ObjectMapper objectMapper;

    private final ManagedExecutor unmanagedExecutor = ManagedExecutor.builder()
            .propagated()
            .cleared(ThreadContext.ALL_REMAINING)
            .build();

    @POST
    @Path("/{year}")
    public Response importBasPlan(@PathParam("year") int year) {
        String fileName = "Kontoplan-BAS-" + year + ".json";
        File jsonFile = new File("src/main/resources/kontoplan/" + fileName);

        if (!jsonFile.exists()) {
            Log.errorf("Import avbröts. Filen %s hittades inte i mappen.", fileName);
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Fel: Filen " + fileName + " hittades inte.")
                    .build();
        }

        try {
            Log.infof("Läser in JSON-fil: %s", fileName);
            List<BasAccountDto> rootNodes = objectMapper.readValue(jsonFile, new TypeReference<>() {});

            unmanagedExecutor.runAsync(() -> {
                try {
                    importService.processBasPlan(rootNodes, year);
                } catch (Exception e) {
                    Log.error("Ett oväntat fel uppstod under importen av BAS-planen", e);
                }
            });

            return Response.accepted()
                    .entity("Import för år " + year + " har startats i bakgrunden.")
                    .build();

        } catch (IOException e) {
            Log.error("Kunde inte parsa JSON-filen", e);
            return Response.serverError().entity("Internt fel vid parsning av JSON.").build();
        }
    }
}