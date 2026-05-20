package org.isak.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.isak.dto.ImportedTransactionDto;
import org.isak.repository.Neo4jTransactionRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

@ApplicationScoped
public class TransactionImportService {

    @Inject
    Neo4jTransactionRepository repository;

    @Inject
    ObjectMapper mapper;

    public void importHistoricalTransactions() {
        Path dirPath = Paths.get("src/main/resources/transaktioner");

        if (!Files.exists(dirPath) || !Files.isDirectory(dirPath)) {
            Log.errorf("Transaktionskatalogen hittades inte: %s", dirPath.toAbsolutePath());
            return;
        }

        try (Stream<Path> paths = Files.walk(dirPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".json"))
                    .forEach(this::importFile);
            Log.info("Import från katalog slutförd.");
        } catch (Exception e) {
            throw new RuntimeException("Ett fel uppstod vid skanning av katalogen: " + e.getMessage(), e);
        }
    }

    private void importFile(Path filePath) {
        try {
            Log.infof("Läser in fil: %s", filePath.getFileName());
            List<ImportedTransactionDto> transactions = mapper.readValue(filePath.toFile(), new TypeReference<>() {});

            for (ImportedTransactionDto tx : transactions) {
                repository.saveExampleTransaction(tx);
            }
            Log.infof("Importerade %d transaktioner från %s", transactions.size(), filePath.getFileName());
        } catch (Exception e) {
            Log.errorf("Kunde inte läsa in filen %s: %s", filePath.getFileName(), e.getMessage());
        }
    }
}