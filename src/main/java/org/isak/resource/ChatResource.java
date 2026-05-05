package org.isak.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.isak.ai.BasAccountingAgent;

@Path("/bas-chat")
public class ChatResource {

    @Inject
    BasAccountingAgent agent;

    @POST
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.TEXT_PLAIN)
    public String chat(String message) {
        try {
            return agent.chat(message);
        } catch (Exception e) {
            return "Fel vid bearbetning: " + e.getMessage();
        }
    }
}
