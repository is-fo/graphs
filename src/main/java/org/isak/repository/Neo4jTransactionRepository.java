package org.isak.repository;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.isak.dto.TransactionDto;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;

import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class Neo4jTransactionRepository {

    @Inject
    Driver neo4jDriver;

    @Inject
    EmbeddingModel embeddingModel;

    public void saveExampleTransaction(TransactionDto tx) {
        Embedding embedding = embeddingModel.embed(tx.description()).content();

        String safeDate = (tx.date() != null && tx.date().length() >= 4) ? tx.date() : "2025-01-01";
        String year = safeDate.substring(0, 4);

        String cypher = """
            MERGE (t:Transaction {id: $id})
            SET t.description = $description,
                t.date = $date,
                t.textEmbedding = $embedding
            
            WITH t
            UNWIND $rows AS row
            CREATE (r:Bokforingsrad {
                id: randomUUID(),
                amount: row.amount,
                type: row.type
            })
            MERGE (a:Account {id: row.accountId})
            
            MERGE (t)-[:HAS_ROW]->(r)
            MERGE (r)-[:BOOKED_ON]->(a)
            """;

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("id", tx.id());
        parameters.put("description", tx.description());
        parameters.put("date", tx.date());
        parameters.put("embedding", embedding.vectorAsList());

        var raderList = tx.rows().stream().map(r -> Map.of(
                "accountId", year + "_" + r.accountNumber(),
                "amount", r.amount(),
                "type", r.type()
        )).toList();
        parameters.put("rows", raderList);

        try (Session session = neo4jDriver.session()) {
            session.run(cypher, parameters);
        }
    }
}
