package org.isak.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.isak.dto.TransactionDto;
import org.isak.repository.Neo4jTransactionRepository;

import java.io.InputStream;
import java.util.List;

@ApplicationScoped
public class TransactionImportService {

    @Inject
    Neo4jTransactionRepository repository;

    @Inject
    ObjectMapper mapper;

    public void importHistoricalTransactions() {
        try (InputStream is = getClass().getResourceAsStream("/transaktioner/claude_ai_februari.json")) {
            if (is == null) {
                throw new RuntimeException("Kunde inte hitta transaktionsfilen.");
            }
            List<TransactionDto> transactions = mapper.readValue(is, new TypeReference<>() {});

            for (TransactionDto tx : transactions) {
                repository.saveExampleTransaction(tx);
            }
            Log.infof("Import slutförd: %s transaktioner inlästa.", transactions.size());
        } catch (Exception e) {
            throw new RuntimeException("Ett fel uppstod vid importen: " + e.getMessage());
        }
    }
}