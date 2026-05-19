package org.isak.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.isak.ai.AccountingFormatterAgent;
import org.isak.ai.AccountingResearcherAgent;
import org.isak.dto.AccountingProposalDto;
import org.isak.dto.ManualInvoiceInputDto;
import org.isak.entity.BookkeepingTransaction;
import org.isak.service.BookkeepingService;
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

    @Inject
    BookkeepingService bookkeepingService;

    @POST
    @Path("/submit-invoice")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response submitInvoice(ManualInvoiceInputDto input) {
        BookkeepingTransaction tx = bookkeepingService.processManualInput(input);
        return Response.ok(tx).build();
    }

    @GET
    @Path("/pending")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPendingTransactions() {
        return Response.ok(BookkeepingTransaction.find("status", "PENDING").list()).build();
    }

    @GET
    @Path("/approved")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getApprovedTransactions() {
        return Response.ok(BookkeepingTransaction.find("status", "APPROVED").list()).build();
    }

    @PUT
    @Path("/{id}/approve")
    public Response approve(@PathParam("id") Long id) {
        bookkeepingService.approveTransaction(id);
        return Response.ok().build();
    }

    @PUT
    @Path("/{id}/reject")
    public Response reject(@PathParam("id") Long id) {
        bookkeepingService.rejectTransaction(id);
        return Response.ok().build();
    }
}