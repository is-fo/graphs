package org.isak.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.isak.ai.AccountingFormatterAgent;
import org.isak.ai.AccountingResearcherAgent;
import org.isak.dto.AccountingProposalDto;
import org.isak.service.TransactionImportService;

@Path("/api/import")
public class TransactionResource {

    @Inject
    TransactionImportService importService;

    @Inject
    AccountingResearcherAgent researcher;

    @Inject
    AccountingFormatterAgent formatter;

    @POST
    @Path("/transactions")
    public Response triggerImport() {
        importService.importHistoricalTransactions();
        return Response.ok("{\"status\":\"success\", \"message\":\"Historiska transaktioner importerade till Neo4j\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    @POST
    @Path("/chat")
    @Consumes(MediaType.TEXT_PLAIN)
    @Produces(MediaType.APPLICATION_JSON)
    public AccountingProposalDto chatWithAgent(String prompt) {
        String rawToolResult = researcher.researchTransaction(prompt);

        return formatter.formatProposal(rawToolResult);
    }
}