package org.isak.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Values;

import java.util.List;

@ApplicationScoped
public class Neo4jAccountRepository {

    @Inject
    Driver driver;

    public void saveAccount(String id, String code, String name, String description, List<String> metadata, List<Float> embedding, String parentId, int year) {
        String cypher = """
                MERGE (a:Account {id: $id})
                SET a.code = $code,
                    a.year = $year,
                    a.name = $name,
                    a.description = $description,
                    a.metadata = $metadata,
                    a.level = size($code),
                    a.embedding = $embedding
                """;

        try (var session = driver.session()) {
            session.executeWrite(tx -> {
                tx.run(cypher, Values.parameters(
                        "id", id,
                        "code", code,
                        "year", year,
                        "name", name,
                        "description", description,
                        "metadata", metadata,
                        "embedding", embedding
                ));

                if (parentId != null && !parentId.isEmpty()) {
                    String relCypher = """
                            MATCH (child:Account {id: $id})
                            MERGE (parent:Account {id: $parentId})
                            MERGE (child)-[:HAS_PARENT]->(parent)
                            """;
                    tx.run(relCypher, Values.parameters(
                            "id", id,
                            "parentId", parentId
                    ));
                }
                return null;
            });
        }
    }
}
