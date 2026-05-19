package org.isak.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.isak.ai.AccountingFormatterAgent;
import org.isak.ai.AccountingResearcherAgent;
import org.isak.dto.AccountingProposalDto;
import org.isak.dto.BokforingsradDto;
import org.isak.dto.ExportedTransactionDto;
import org.isak.dto.ManualInvoiceInputDto;
import org.isak.entity.BookkeepingTransaction;
import org.isak.entity.TransactionRow;

import java.io.File;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class BookkeepingService {

    @Inject
    AccountingResearcherAgent researcher;

    @Inject
    AccountingFormatterAgent formatter;

    @Inject
    ObjectMapper objectMapper;

    @Transactional
    public BookkeepingTransaction processManualInput(ManualInvoiceInputDto input) {
        String prompt = String.format(
                "Faktura från leverantör: %s. Datum: %s. Beskrivning: %s. Totalt belopp: %s kr. Varav moms: %s kr.",
                input.supplierName(), input.date(), input.description(), input.totalAmount(), input.vatAmount()
        );

        String rawToolResult = researcher.researchTransaction(prompt);
        AccountingProposalDto proposal = formatter.formatProposal(rawToolResult);

        BookkeepingTransaction tx = new BookkeepingTransaction();
        tx.transactionDate = input.date();
        tx.supplierName = input.supplierName();
        tx.description = input.description();
        tx.totalAmount = input.totalAmount();
        tx.momsAmount = input.vatAmount();
        tx.status = "PENDING";
        tx.aiReasoning = proposal.reasoning();
        tx.aiExplanation = proposal.explanation();

        tx.rows = proposal.rows().stream().map(dto -> {
            TransactionRow row = new TransactionRow();
            row.accountNumber = dto.accountNumber();
            row.amount = dto.amount();
            row.type = dto.type();
            return row;
        }).toList();

        tx.persist();
        return tx;
    }

    @Transactional
    public void approveTransaction(Long id) {
        BookkeepingTransaction tx = BookkeepingTransaction.findById(id);
        if (tx != null) {
            tx.status = "APPROVED";
            exportToJson(tx);
        }
    }

    @Transactional
    public void rejectTransaction(Long id) {
        BookkeepingTransaction tx = BookkeepingTransaction.findById(id);
        if (tx != null) {
            tx.status = "REJECTED";
        }
    }

    private void exportToJson(BookkeepingTransaction tx) {
        try {
            File dir = new File("src/main/resources/transaktioner");
            if (!dir.exists()) {
                if (!dir.mkdirs()) {
                    throw new RuntimeException("Could not create directory: " + dir.getAbsolutePath());
                }
            }

            String filename = "approved_" + tx.supplierName.replaceAll("\\s+", "_").toLowerCase() + "_" + tx.id + ".json";
            File file = new File(dir, filename);

            List<BokforingsradDto> radDtos = tx.rows.stream()
                    .map(r -> new BokforingsradDto(r.accountNumber, r.amount, r.type))
                    .toList();

            ExportedTransactionDto exportDto = new ExportedTransactionDto(
                    String.valueOf(tx.id),
                    tx.transactionDate != null ? tx.transactionDate.toString() : "2025-01-01",
                    "SUPPLIER_INVOICE",
                    tx.supplierName,
                    tx.description,
                    tx.totalAmount,
                    tx.momsAmount,
                    tx.status,
                    tx.aiReasoning,
                    tx.aiExplanation,
                    radDtos
            );

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, List.of(exportDto));

            Log.info("Exporterade godkänd transaktion till: " + file.getAbsolutePath());
        } catch (IOException e) {
            Log.error("Kunde inte exportera transaktion till JSON:");
        }
    }
}