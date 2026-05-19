package org.isak.resource;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.isak.entity.AccountCache;

@Path("/admin/cache")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CacheResource {

    @PATCH
    @Path("/invalidate/{id}")
    @Transactional
    public Response invalidate(@PathParam("id") String id) {
        AccountCache entity = AccountCache.findById(id);
        if (entity == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        entity.isValid = false;
        return Response.ok("Konto " + id + " kommer att genereras om vid nästa import.").build();
    }

    @PATCH
    @Path("/invalidate-all")
    @Transactional
    public Response invalidateAll() {
        long updatedCount = AccountCache.update("isValid = false");

        return Response.ok("Invaliderade " + updatedCount + " cache-poster. Alla kommer att genereras om vid nästa import.").build();
    }

    @DELETE
    @Path("/clear-all")
    @Transactional
    public Response clearAll() {
        long deletedCount = AccountCache.deleteAll();
        return Response.ok("Raderade " + deletedCount + " poster från cachen.").build();
    }
}
