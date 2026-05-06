package org.isak.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.data.embedding.Embedding;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Values;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class BasKnowledgeTool {

    @Inject
    EmbeddingModel embeddingModel;

    @Inject
    Driver neo4jDriver;

    public record BasAccountResult(
            String code,
            int year,
            String description,
            String parentCode,
            List<String> childrenCodes,
            double relevanceScore
    ) {
    }

    @Tool("Sök i BAS-kontoplanens kunskapsgraf. Returnerar relevanta konton, deras rätta kontonummer, år, samt hierarki.")
    public List<BasAccountResult> searchBasAccounts(
            @P("Sökfrågan, en beskrivning eller transaktion (t.ex. 'köp av kontorsmaterial')") String searchQuery,
            @P("Ett specifikt år om användaren anger det (t.ex. 2024). Sätt till null om inget år nämns.") Integer targetYear
    ) {
        Embedding queryEmbedding = embeddingModel.embed(searchQuery).content();

        String cypherQuery = """
                    CALL db.index.vector.queryNodes('account_embeddings', 20, $embedding)
                    YIELD node AS account, score
                
                    WHERE $targetYear IS NULL OR account.year = $targetYear
                
                    WITH account, score
                    ORDER BY score DESC, account.year DESC
                
                    WITH account.code AS code,
                         head(collect(account)) AS account,
                         head(collect(score)) AS score
                    LIMIT 3
                
                    OPTIONAL MATCH (account)-[:HAS_PARENT]->(parent:Account)
                    OPTIONAL MATCH (child:Account)-[:HAS_PARENT]->(account)
                
                    RETURN code,
                           account.year AS year,
                           account.description AS description,
                           parent.code AS parentCode,
                           collect(child.code) AS childrenCodes,
                           score
                    ORDER BY score DESC
                """;

        try (Session session = neo4jDriver.session()) {
            return session.run(cypherQuery,
                            Values.parameters(
                                    "embedding", queryEmbedding.vectorAsList(),
                                    "targetYear", targetYear
                            ))
                    .list(record -> new BasAccountResult(
                            record.get("code").asString(),
                            record.get("year").asInt(),
                            record.get("description").asString(),
                            record.get("parentCode").isNull() ? null : record.get("parentCode").asString(),
                            record.get("childrenCodes").asList(org.neo4j.driver.Value::asString),
                            record.get("score").asDouble()
                    ));
        }
    }
}
