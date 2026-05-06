package org.isak.tool;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.embedding.EmbeddingModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Session;
import org.neo4j.driver.Values;
import org.neo4j.driver.types.MapAccessor;

@ApplicationScoped
public class TransactionKnowledgeTool {

    @Inject
    Driver neo4jDriver;

    @Inject
    EmbeddingModel embeddingModel;

    @Tool("Sök efter historiska transaktioner och beräkna automatiskt de nya beloppen för konteringen.")
    public String findSimilarHistoricalTransactions(
            @P("Fakturatexten. MÅSTE skickas in som en ren textsträng, skicka INTE in ett JSON-objekt.") String invoiceText,
            @P("Fakturabeloppet som en siffra. MÅSTE skickas in som ett rent nummer.") Double newAmount
    ) {

        var embedding = embeddingModel.embed(invoiceText).content().vectorAsList();

        String cypher = """
                CALL db.index.vector.queryNodes('transaction_text_embeddings', 1, $embedding) 
                YIELD node AS t, score
                
                MATCH (t)-[:HAS_ROW]->(r:Bokforingsrad)-[:BOOKED_ON]->(a:Account)
                
                WITH t, score,   {
                    konto: a.code, 
                    namn: a.name, 
                    typ: r.type, 
                    belopp: r.amount
                } AS radInfo
                
                RETURN t.description AS description, score AS similarity, collect(radInfo) AS kontering
                """;

        try (Session session = neo4jDriver.session()) {
            var result = session.run(cypher, Values.parameters("embedding", embedding));

            if (!result.hasNext()) {
                return "Hittade ingen historik."; //TODO: här ska staffetpinnen lämnas över till agent 3 som gör ett försök
            }

            Record rec = result.single();

            double similarityScore = rec.get("similarity").asDouble();

            if (similarityScore < 0.75) {
                return "INSUFFICIENT_DATA: Hittade en liknande transaktion, men matchningen var för svag (score: " + similarityScore + "). Gissa INTE."; // TODO: --> agent 3
            }

            var rows = rec.get("kontering").asList(MapAccessor::asMap);

            // TODO: det här antar att det högsta beloppet på fakturan är totalbeloppet, vilket kanske inte alltid stämmer
            double historicalBaseAmount = 0.0;
            for (var row : rows) {
                double radBelopp = ((Number) row.get("belopp")).doubleValue();
                if (radBelopp > historicalBaseAmount) {
                    historicalBaseAmount = radBelopp;
                }
            }
            double scaleFactor = (newAmount != null && historicalBaseAmount > 0) ? newAmount / historicalBaseAmount : 1.0;

            StringBuilder sb = new StringBuilder();
            sb.append("Detta är den deterministiskt uträknade konteringen du MÅSTE använda. Föreslå EXAKT dessa rows:\n");

            for (var rad : rows) {
                double rawNewAmount = ((Number) rad.get("belopp")).doubleValue() * scaleFactor;
                double roundedAmount = Math.round(rawNewAmount * 100.0) / 100.0;

                sb.append(String.format("- %s: Konto %s (%s), Belopp: %s\n", rad.get("typ"), rad.get("konto"), rad.get("namn"), roundedAmount));
            }

            return sb.toString();
        }
    }
}